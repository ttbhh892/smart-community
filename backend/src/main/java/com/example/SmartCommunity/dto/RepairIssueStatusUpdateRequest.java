package com.example.SmartCommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RepairIssueStatusUpdateRequest {

    @NotBlank
    private String status;

    private Long operatorID;

    @Size(max = 512)
    private String remark;
}
