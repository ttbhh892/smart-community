package com.example.SmartCommunity.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MutualAidTaskRequest {

    @NotNull
    private Long publisherID;

    private Long areaID;

    @NotBlank
    @Size(max = 64)
    private String category;

    @NotBlank
    @Size(max = 128)
    private String title;

    @NotBlank
    @Size(max = 1000)
    private String description;

    @Size(max = 256)
    private String serviceAddress;

    @NotNull
    @Min(0)
    private Integer pointsReward;
}
