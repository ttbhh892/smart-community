package com.example.SmartCommunity.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MutualAidActionRequest {
    private Long operatorID;
    private Long helperID;
    @Size(max = 512)
    private String proofUrl;
    @Size(max = 512)
    private String remark;
}
