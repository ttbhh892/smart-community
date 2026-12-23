package com.example.SmartCommunity.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnomalyDTO {
    private String eventId;
    private String eventType;
    private Integer processStatus;
    private String eventTimestamp;
    private String imageData;
    private String eventAnalysis;
    private String eventBackground;

    public AnomalyDTO() {
    }

    public AnomalyDTO(String eventId, String eventType, Integer processStatus,
                      String eventTimestamp, String imageData, String eventAnalysis, String eventBackground) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.processStatus = processStatus;
        this.eventTimestamp = eventTimestamp;
        this.imageData = imageData;
        this.eventAnalysis = eventAnalysis;
        this.eventBackground = eventBackground;
    }
}