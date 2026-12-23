package com.example.SmartCommunity.dto;

import com.example.SmartCommunity.model.HouseBindingStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class HouseBindingReviewRequest {

    @NotNull
    private HouseBindingStatus status;

    @NotNull
    private Long reviewerID;

    @Size(max = 512)
    private String remark;
}
