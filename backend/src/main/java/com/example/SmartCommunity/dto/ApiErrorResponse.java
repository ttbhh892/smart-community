package com.example.SmartCommunity.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiErrorResponse {
    private int code;
    private String message;
    private String path;
    private Instant timestamp;
}
