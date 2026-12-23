package com.example.SmartCommunity.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class DecisionDataDTO {
    @JsonProperty("eventType")
    private String eventType;

    @JsonProperty("eventTimestamp")
    private String eventTimestamp;

    @JsonProperty("eventAnalysis")
    private String eventAnalysis;

    @JsonProperty("eventBackground")
    private String eventBackground;
}