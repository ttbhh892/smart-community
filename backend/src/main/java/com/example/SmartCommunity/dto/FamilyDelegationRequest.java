package com.example.SmartCommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import lombok.Data;

@Data
public class FamilyDelegationRequest {
    @NotNull
    private Long grantorID;

    @NotNull
    private Long granteeID;

    @NotBlank
    @Size(max = 256)
    private String scopes;

    private Instant expiresAt;
}
