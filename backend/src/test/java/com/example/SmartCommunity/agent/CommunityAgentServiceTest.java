package com.example.SmartCommunity.agent;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.SmartCommunity.dto.ChatMessageDTO;
import com.example.SmartCommunity.model.AgentExecutionLog;
import com.example.SmartCommunity.model.AiMessage;
import com.example.SmartCommunity.model.UserMessage;
import com.example.SmartCommunity.repository.AgentExecutionLogRepository;
import com.example.SmartCommunity.util.AiResponseGenerator;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CommunityAgentServiceTest {
    @Mock private AiResponseGenerator model;
    @Mock private AgentKnowledgeService knowledgeService;
    @Mock private AgentToolService toolService;
    @Mock private AgentExecutionLogRepository logRepository;
    private CommunityAgentService service;

    @BeforeEach
    void setUp() {
        service = new CommunityAgentService(model, knowledgeService, toolService, logRepository);
    }

    @Test
    void highRiskRequestIsStoppedBeforeModelAndTools() throws Exception {
        String result = service.execute(3L, 10L, "帮我兑换这个权益", null, List.of());

        assertTrue(result.contains("需要你本人确认"));
        verify(model, never()).generateResponse(any());
        verify(toolService, never()).execute(any(), any());
        ArgumentCaptor<AgentExecutionLog> log = ArgumentCaptor.forClass(AgentExecutionLog.class);
        verify(logRepository).save(log.capture());
        assertTrue(log.getValue().getConfirmationRequired());
    }

    @Test
    void outOfScopeQuestionIsRejectedBeforeKnowledgeToolsAndModel() throws Exception {
        String result = service.execute(3L, 10L, "帮我用 Java 写一个排序算法", null, List.of());

        assertTrue(result.contains("智慧社区专用客服"));
        verify(knowledgeService, never()).retrieve(any(), any(Integer.class));
        verify(toolService, never()).execute(any(), any());
        verify(model, never()).generateResponse(any());

        ArgumentCaptor<AgentExecutionLog> log = ArgumentCaptor.forClass(AgentExecutionLog.class);
        verify(logRepository).save(log.capture());
        assertEquals("OUT_OF_SCOPE", log.getValue().getIntent());
        assertEquals("DOMAIN_GUARD", log.getValue().getModelProvider());
        assertEquals(0, log.getValue().getKnowledgeHits());
    }

    @Test
    void greetingUsesLocalReplyWithoutCallingModel() throws Exception {
        String result = service.execute(3L, 10L, "你好", null, List.of());

        assertTrue(result.contains("社区报修"));
        verify(knowledgeService, never()).retrieve(any(), any(Integer.class));
        verify(toolService, never()).execute(any(), any());
        verify(model, never()).generateResponse(any());
    }

    @Test
    void modelFailureFallsBackToVerifiedToolResult() throws Exception {
        when(knowledgeService.retrieve("我的积分是多少", 3)).thenReturn(List.of());
        when(toolService.execute(10L, "我的积分是多少"))
                .thenReturn(new AgentToolService.ToolResult(
                        List.of("query_points_account"), List.of("当前居民可用积分：80。")));
        when(model.generateResponse(any())).thenThrow(new RuntimeException("model offline"));

        String result = service.execute(3L, 10L, "我的积分是多少", null, List.of());

        assertTrue(result.contains("80"));
        ArgumentCaptor<AgentExecutionLog> log = ArgumentCaptor.forClass(AgentExecutionLog.class);
        verify(logRepository).save(log.capture());
        assertTrue(log.getValue().getFallbackUsed());
    }

    @Test
    void verifiedKnowledgeAndToolDataAreInjectedIntoPrompt() throws Exception {
        when(knowledgeService.retrieve("怎么查报修", 3)).thenReturn(List.of("【在线报修】知识片段"));
        when(toolService.execute(10L, "怎么查报修"))
                .thenReturn(new AgentToolService.ToolResult(
                        List.of("query_my_repairs"), List.of("当前居民最近报修：#1 漏水（Processing）")));
        when(model.generateResponse(any())).thenReturn(new ChatMessageDTO("assistant", null, "请查看工单。"));

        service.execute(3L, 10L, "怎么查报修", null, List.of());

        ArgumentCaptor<ChatMessageDTO> prompt = ArgumentCaptor.forClass(ChatMessageDTO.class);
        verify(model).generateResponse(prompt.capture());
        assertTrue(prompt.getValue().getText().contains("知识片段"));
        assertTrue(prompt.getValue().getText().contains("#1 漏水"));
        assertTrue(prompt.getValue().getText().contains("不得推测其他居民数据"));
    }

    @Test
    void procedureQuestionFallsBackToKnowledgeInstructions() throws Exception {
        when(knowledgeService.retrieve("怎么提交报修", 3))
                .thenReturn(List.of("【在线报修】居民填写标题、类别、故障描述和完整位置后提交。"));
        when(toolService.execute(10L, "怎么提交报修"))
                .thenReturn(new AgentToolService.ToolResult(List.of(), List.of()));
        when(model.generateResponse(any())).thenThrow(new RuntimeException("model offline"));

        String result = service.execute(3L, 10L, "怎么提交报修", null, List.of());

        assertTrue(result.contains("社区知识库模式"));
        assertTrue(result.contains("填写标题、类别、故障描述和完整位置"));
        ArgumentCaptor<AgentExecutionLog> log = ArgumentCaptor.forClass(AgentExecutionLog.class);
        verify(logRepository).save(log.capture());
        assertTrue("COMMUNITY_SERVICE_GUIDE".equals(log.getValue().getIntent()));
    }

    @Test
    void sendsPreviousTurnsAsRoleBasedConversationHistory() throws Exception {
        UserMessage previousUser = new UserMessage();
        previousUser.setId(1L);
        previousUser.setContentText("怎么提交报修？");
        AiMessage previousAssistant = new AiMessage();
        previousAssistant.setId(2L);
        previousAssistant.setUserMessage(previousUser);
        previousAssistant.setContentText("进入报修管理并填写故障信息。 ");
        previousUser.getAiMessages().add(previousAssistant);

        String contextualQuery = "怎么提交报修？\n本轮追问：如果情况很紧急怎么办？";
        when(knowledgeService.retrieve(contextualQuery, 3)).thenReturn(List.of());
        when(toolService.execute(10L, contextualQuery))
                .thenReturn(new AgentToolService.ToolResult(List.of(), List.of()));
        when(model.generateResponse(any()))
                .thenReturn(new ChatMessageDTO("assistant", null, "请先确保人身安全。"));

        service.execute(
                3L, 10L, "如果情况很紧急怎么办？", null, List.of(previousUser));

        ArgumentCaptor<ChatMessageDTO> request = ArgumentCaptor.forClass(ChatMessageDTO.class);
        verify(model).generateResponse(request.capture());
        assertEquals(2, request.getValue().getHistory().size());
        assertEquals("user", request.getValue().getHistory().get(0).getRole());
        assertEquals("怎么提交报修？", request.getValue().getHistory().get(0).getText());
        assertEquals("assistant", request.getValue().getHistory().get(1).getRole());
        assertTrue(request.getValue().getText().contains("本轮问题"));
        assertTrue(!request.getValue().getText().contains("【最近对话】"));
    }

    @Test
    void unrelatedCompleteQuestionDoesNotBorrowPreviousCommunityTopic() throws Exception {
        UserMessage previousUser = new UserMessage();
        previousUser.setContentText("怎么提交报修？");

        String result = service.execute(
                3L, 10L, "帮我写一篇人工智能论文", null, List.of(previousUser));

        assertTrue(result.contains("只能协助处理"));
        verify(knowledgeService, never()).retrieve(any(), any(Integer.class));
        verify(toolService, never()).execute(any(), any());
        verify(model, never()).generateResponse(any());
    }

    @Test
    void genericSubmissionQuestionIsNotTreatedAsCommunityProcedure() throws Exception {
        String result = service.execute(
                3L, 10L, "如何提交课程作业？", null, List.of());

        assertTrue(result.contains("智慧社区专用客服"));
        verify(knowledgeService, never()).retrieve(any(), any(Integer.class));
        verify(toolService, never()).execute(any(), any());
        verify(model, never()).generateResponse(any());
    }
}
