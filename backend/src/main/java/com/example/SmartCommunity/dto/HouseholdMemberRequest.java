package com.example.SmartCommunity.dto;

import com.example.SmartCommunity.model.HouseholdRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class HouseholdMemberRequest {
    @NotNull
    private Long operatorID;

    @NotNull
    private Long userID;

    @NotNull
    private HouseholdRole householdRole;

    @Size(max = 64)
    private String relation;
}
