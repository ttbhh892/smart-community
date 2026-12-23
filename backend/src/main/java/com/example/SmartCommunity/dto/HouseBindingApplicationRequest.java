package com.example.SmartCommunity.dto;

import com.example.SmartCommunity.model.HouseholdRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class HouseBindingApplicationRequest {

    @NotNull
    private Long residentID;

    private Long houseID;

    private Long areaID;

    @Size(max = 128)
    private String buildingName;

    @Size(max = 64)
    private String unitName;

    @Size(max = 64)
    private String roomNumber;

    @NotNull
    private HouseholdRole householdRole;

    @Size(max = 512)
    private String proofUrl;
}
