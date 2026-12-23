package com.example.SmartCommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PrivacyConsentRequest {
    @NotNull
    private Long userID;

    @NotBlank
    @Size(max = 32)
    private String version;

    @NotNull
    private Boolean granted;
}
