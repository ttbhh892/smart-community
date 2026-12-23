package com.example.SmartCommunity.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RewardItemRequest {
    @NotBlank
    @Size(max = 128)
    private String rewardName;
    @Size(max = 512)
    private String description;
    @NotNull
    @Min(1)
    private Integer pointsPrice;
    @NotNull
    @Min(0)
    private Integer stock;
    private Boolean enabled;
}
