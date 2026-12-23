package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.dto.RewardItemRequest;
import com.example.SmartCommunity.dto.RewardRedemptionRequest;
import com.example.SmartCommunity.model.RewardItem;
import com.example.SmartCommunity.model.RewardRedemption;
import com.example.SmartCommunity.service.FamilyDelegationService;
import com.example.SmartCommunity.service.RewardService;
import com.example.SmartCommunity.security.CurrentPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "积分权益")
@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    private final RewardService service;
    private final FamilyDelegationService delegationService;
    private final CurrentPrincipal currentPrincipal;

    public RewardController(
            RewardService service,
            FamilyDelegationService delegationService,
            CurrentPrincipal currentPrincipal) {
        this.service = service;
        this.delegationService = delegationService;
        this.currentPrincipal = currentPrincipal;
    }

    @Operation(summary = "创建可兑换权益")
    @PostMapping
    public ResponseEntity<RewardItem> createReward(@Valid @RequestBody RewardItemRequest request) {
        currentPrincipal.requireAdminID();
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createReward(request));
    }

    @Operation(summary = "查询可兑换权益")
    @GetMapping
    public List<RewardItem> listRewards(@RequestParam(required = false) Boolean onlyEnabled) {
        return service.listRewards(onlyEnabled);
    }

    @Operation(summary = "兑换权益")
    @PostMapping("/{id}/redemptions")
    public RewardRedemption redeem(
            @PathVariable Long id,
            @Valid @RequestBody RewardRedemptionRequest request) {
        request.setUserID(currentPrincipal.requireResidentID());
        return service.redeem(id, request);
    }

    @Operation(summary = "查询权益兑换记录")
    @GetMapping("/redemptions")
    public List<RewardRedemption> listRedemptions(
            @RequestParam(required = false) Long userID,
            @RequestParam(required = false) Long operatorID) {
        if (currentPrincipal.isAdmin()) {
            currentPrincipal.requireAdminID();
        } else {
            Long currentUserID = currentPrincipal.requireResidentID();
            userID = userID == null ? currentUserID : userID;
            delegationService.ensureSelfOrDelegated(userID, currentUserID, "POINTS");
        }
        return service.listRedemptions(userID);
    }
}
