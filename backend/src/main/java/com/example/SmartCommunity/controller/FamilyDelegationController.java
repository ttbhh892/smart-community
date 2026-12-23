package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.dto.FamilyDelegationRequest;
import com.example.SmartCommunity.model.FamilyDelegation;
import com.example.SmartCommunity.service.FamilyDelegationService;
import com.example.SmartCommunity.security.CurrentPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "亲情账号授权")
@RestController
@RequestMapping("/api/family-delegations")
public class FamilyDelegationController {

    private final FamilyDelegationService service;
    private final CurrentPrincipal currentPrincipal;

    public FamilyDelegationController(FamilyDelegationService service, CurrentPrincipal currentPrincipal) {
        this.service = service;
        this.currentPrincipal = currentPrincipal;
    }

    @Operation(summary = "创建亲情账号授权")
    @PostMapping
    public FamilyDelegation create(@Valid @RequestBody FamilyDelegationRequest request) {
        request.setGrantorID(currentPrincipal.requireResidentID());
        return service.create(request);
    }

    @Operation(summary = "查询当前用户相关授权")
    @GetMapping
    public List<FamilyDelegation> list(@RequestParam Long userID) {
        if (currentPrincipal.isResident()) {
            userID = currentPrincipal.requireResidentID();
        } else {
            currentPrincipal.requireAdminID();
        }
        return service.list(userID);
    }

    @Operation(summary = "撤销亲情账号授权")
    @DeleteMapping("/{id}")
    public FamilyDelegation revoke(@PathVariable Long id, @RequestParam Long operatorID) {
        return service.revoke(id, currentPrincipal.requireResidentID());
    }
}
