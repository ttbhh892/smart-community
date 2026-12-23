package com.example.SmartCommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PropertyHouseRequest {

    private Long areaID;

    @NotBlank(message = "楼栋不能为空")
    @Size(max = 128)
    private String buildingName;

    @NotBlank(message = "单元不能为空")
    @Size(max = 64)
    private String unitName;

    @NotBlank(message = "房号不能为空")
    @Size(max = 64)
    private String roomNumber;

    @Size(max = 64)
    private String houseType;

    private Boolean enabled;
}
