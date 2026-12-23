package com.example.SmartCommunity.dto;

import com.example.SmartCommunity.model.UserMessage;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class ChatMessageDTO {
    private String role;
    private String image_url = null;
    private String text = null;
    /**
     * 同一话题中已经完成的历史消息，按时间升序保存。
     * 该字段只用于后端调用模型，不改变前端现有请求格式。
     */
    private List<ChatMessageDTO> history = new ArrayList<>();

    public ChatMessageDTO(String role, String image_url, String text) {
        this.role = role;
        this.image_url = image_url;
        this.text = text;
    }

    public ChatMessageDTO(UserMessage userMessage) {
        this.role = "user";

        if (userMessage.getContentText() != null) {
            this.text = userMessage.getContentText();
        }

        if (userMessage.getContentImage() != null) {
            this.image_url = userMessage.getContentImage();
        }
    }
}
