package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.dto.PrivacyConsentRequest;
import com.example.SmartCommunity.model.PrivacyConsent;
import com.example.SmartCommunity.service.PrivacyConsentService;
import com.example.SmartCommunity.security.CurrentPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "隐私授权")
@RestController
@RequestMapping("/api/privacy-consents")
public class PrivacyConsentController {

    private final PrivacyConsentService service;
    private final CurrentPrincipal currentPrincipal;

    public PrivacyConsentController(PrivacyConsentService service, CurrentPrincipal currentPrincipal) {
        this.service = service;
        this.currentPrincipal = currentPrincipal;
    }

    @Operation(summary = "查询用户隐私授权记录")
    @GetMapping
    public List<PrivacyConsent> list(@RequestParam Long userID) {
        if (currentPrincipal.isResident()) {
            userID = currentPrincipal.requireResidentID();
        } else {
            currentPrincipal.requireAdminID();
        }
        return service.list(userID);
    }

    @Operation(summary = "新增隐私授权或撤销记录")
    @PutMapping("/{type}")
    public PrivacyConsent update(
            @PathVariable String type,
            @Valid @RequestBody PrivacyConsentRequest request) {
        request.setUserID(currentPrincipal.requireResidentID());
        return service.update(type, request);
    }
}
