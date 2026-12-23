package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.dto.UserMessageDTO;
import com.example.SmartCommunity.dto.FireInformationDTO;
import com.example.SmartCommunity.dto.UserMessageRequestDTO;
import com.example.SmartCommunity.model.ChatTopic;
import com.example.SmartCommunity.model.UserMessage;
import com.example.SmartCommunity.service.AiAssistantService;
import com.example.SmartCommunity.security.CurrentPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;

import java.util.List;

@Tag(name="AI助手接口",description = """
        ChatTopic 指的是对话的主题，对应的是 ChatGPT 左侧的那一列(点击之后可以切换到不同对话的那个)
        一个 User 对应多个 ChatTopic，目前一对一即可
        一个 ChatTopic 对应多个 UserMessage，一个 UserMessage 对应多个 AiMessage""")
@RestController
@RequestMapping("/api/ai-assistant")
public class AiAssistantController {

    private final AiAssistantService aiAssistantService;
    private final CurrentPrincipal currentPrincipal;

    @Autowired
    public AiAssistantController(AiAssistantService aiAssistantService, CurrentPrincipal currentPrincipal) {
        this.aiAssistantService = aiAssistantService;
        this.currentPrincipal = currentPrincipal;
    }

    @Operation(summary="用户发送信息给AI",description = "传入topicId，文本内容，图片url，返回AI的回复")
    @PostMapping("/process-message")
    public ResponseEntity<String> processMessage(
            @RequestParam Long topicId,
            @RequestParam Long userId,
            @RequestBody UserMessageRequestDTO userMessageRequestDTO) {
        try {
            String userMessageContent = userMessageRequestDTO.getUserMessageContent();
            String userImageContent = userMessageRequestDTO.getUserImageContent();
            if (userMessageContent == null) {
                return ResponseEntity.badRequest().body("User content is required.");
            }
            String response = aiAssistantService.getAiResponse(
                    topicId,
                    currentPrincipal.requireResidentID(),
                    userMessageContent,
                    userImageContent);
            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing message: "
                                                                                + e.getMessage());
        }
    }
    @Operation(summary="用户发送信息给AI",description = "传入topicId，文本内容，图片url，返回AI的回复")
    @PostMapping("/get-message")
    public ResponseEntity<String> GetMessage(
            @RequestBody UserMessageRequestDTO userMessageRequestDTO) {
        try {
            String userMessageContent = userMessageRequestDTO.getUserMessageContent();
            String userImageContent = userMessageRequestDTO.getUserImageContent();
            if (userMessageContent == null) {
                return ResponseEntity.badRequest().body("User content is required.");
            }
            String response = aiAssistantService.getAiResponse(userMessageContent, userImageContent);
            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing message: "
                    + e.getMessage());
        }
    }

    @Operation(summary = "获取ChatTopic对应的UserMessage",description = """
            **传入三个参数**: topicId, offset, limit\
            topicId 不用多说
            offset 和 limit 是偏移量
            例如，我要获取最新的 10 条消息，offset = 0, limit = 10
            我要获取之后的 10 条消息，offset = 10, limit = 10
            要求 offset 是 limit 的倍数
            **返回值是分页的内容**:有三个，_embedded, "_links", "page"
            "_embedded" 里面有一个 "userMessageDTOList"，是真正的信息，注意是倒序排列的
            "_links"里面是分页的几个地址，去了之后可以获取对应分页的内容，first是第一页，self是自己这一页，next是下一页，last是最后一页
            "page" 是分页的信息，具体包括一页的大小、元素个数、总页数等等
            这部分应该只需要使用 _embedded 部分，可以使用 topicId = 3 去测试""")
    @GetMapping("/messages/{topicId}")
    public ResponseEntity<PagedModel<EntityModel<UserMessageDTO>>> getMessagesByTopicId(
            @PathVariable Long topicId,
            @RequestParam @NotNull Long userId,
            @RequestParam @NotNull Integer offset,
            @RequestParam @NotNull Integer limit) {
        try {
            // 调用 Service 获取封装好的 PagedModel
            PagedModel<EntityModel<UserMessageDTO>> pagedModel =
                    aiAssistantService.getMessagesByTopicIdPaged(
                            topicId,
                            currentPrincipal.requireResidentID(),
                            offset,
                            limit);
            return ResponseEntity.ok(pagedModel);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @Operation(summary = "获取用户对应的ChatTopic")
    @GetMapping("/topics/{userId}")
    public ResponseEntity<List<ChatTopic>> getTopicsByUserId(@PathVariable Long userId) {
        try {
            List<ChatTopic> topics = aiAssistantService.getTopicsByUserId(
                    currentPrincipal.requireResidentID());
            return ResponseEntity.ok(topics);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @Operation(summary = "删除ChatTopic")
    @DeleteMapping("/deleteTopic/{topicId}")
    public ResponseEntity<String> deleteTopicById(@PathVariable Long topicId,
                                                   @RequestParam @NotNull Long userId) {
        try {
            aiAssistantService.deleteTopicById(topicId, currentPrincipal.requireResidentID());
            return ResponseEntity.ok("Topic deleted successfully.");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting topic: " + e.getMessage());
        }
    }

    @Operation(summary = "新增ChatTopic")
    @PostMapping("/newTopic")
    public ResponseEntity<ChatTopic> createTopic(
            @RequestParam @NotNull Long userId,
            @RequestParam @NotNull String topicName) {
        try {
            ChatTopic topic =
                    aiAssistantService.createTopic(currentPrincipal.requireResidentID(), topicName);
            return ResponseEntity.ok(topic);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @Operation(summary = "更新ChatTopic的名字",description = "传入TopicId和的新名字")
    @PutMapping("/updateTopic/{topicId}")
    public ResponseEntity<String> updateTopicName(
            @PathVariable Long topicId,
            @RequestParam @NotNull String newTopicName) {
        try {
            aiAssistantService.updateTopicName(
                    topicId,
                    currentPrincipal.requireResidentID(),
                    newTopicName);
            return ResponseEntity.ok("Topic updated successfully.");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating topic: " + e.getMessage());
        }
    }

    @Operation(summary = "根据图片和文字信息，判断火灾可能的原因")
    @PostMapping("/receive-fire-response")
    public ResponseEntity<String> receiveFireResponse(
        @RequestBody FireInformationDTO fireInformationDTO) {
        try {
            String info_prompt = "当前某一个地方发生了火灾，火灾现场的图片我已经提供给你。以下是图片中火灾相关信息说明：\n";
            String info_time = "图片拍摄时间：" + fireInformationDTO.getTime() + "\n";
            String info_address = "图片拍摄地点：" + fireInformationDTO.getAddress() + "\n";
            String info_temp = "最高温度（摄氏度）：" + fireInformationDTO.getTemperature() + "\n";
            String instruction = "请根据图片内容，结合以上信息，初步判断火灾发生的可能原因。";

            StringBuilder content = new StringBuilder(info_prompt);
            content.append(info_time);
            content.append(info_address);
            content.append(info_temp);
            content.append(instruction);

            //String image_prefix = "data:image/png;base64,";
            //StringBuilder image = new StringBuilder(image_prefix);
            String userImageContent=fireInformationDTO.getImg();
            //image.append(fireInformationDTO.getImg());

            String userMessageContent = content.toString();
            //String userImageContent = image.toString();
            if (userMessageContent == null) {
                return ResponseEntity.badRequest().body("User content is required.");
            }
            String response = aiAssistantService.getAiResponse(userMessageContent, userImageContent);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing message: "
                    + e.getMessage());
        }
    }
}
