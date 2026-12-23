package com.example.SmartCommunity.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostbackDTO {
    private Boolean ack;
    private String eventType;
    private String eventTimestamp;
    private String taskId;
    private String audioUrl;
    private String videoUrl;

    public PostbackDTO() {
    }

    public PostbackDTO(Boolean ack, String eventType, String eventTimestamp,
                       String taskId, String audioUrl, String videoUrl) {
        this.ack = ack;
        this.eventType = eventType;
        this.eventTimestamp = eventTimestamp;
        this.taskId = taskId;
        this.audioUrl = audioUrl;
        this.videoUrl = videoUrl;
    }
}