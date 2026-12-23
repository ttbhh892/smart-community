package com.example.SmartCommunity.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RewardRedemptionRequest {
    @NotNull
    private Long userID;

    @NotBlank
    private String requestID;
}
