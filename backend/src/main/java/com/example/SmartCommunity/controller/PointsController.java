package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.model.PointsAccount;
import com.example.SmartCommunity.model.PointsLedger;
import com.example.SmartCommunity.service.FamilyDelegationService;
import com.example.SmartCommunity.service.PointsService;
import com.example.SmartCommunity.security.CurrentPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "居民积分")
@RestController
@RequestMapping("/api/points")
public class PointsController {

    private final PointsService service;
    private final FamilyDelegationService delegationService;
    private final CurrentPrincipal currentPrincipal;

    public PointsController(
            PointsService service,
            FamilyDelegationService delegationService,
            CurrentPrincipal currentPrincipal) {
        this.service = service;
        this.delegationService = delegationService;
        this.currentPrincipal = currentPrincipal;
    }

    @Operation(summary = "查询用户积分账户")
    @GetMapping("/accounts/{userID}")
    public PointsAccount getAccount(
            @PathVariable Long userID,
            @RequestParam(required = false) Long operatorID) {
        if (currentPrincipal.isAdmin()) {
            currentPrincipal.requireAdminID();
        } else {
            delegationService.ensureSelfOrDelegated(
                    userID,
                    currentPrincipal.requireResidentID(),
                    "POINTS");
        }
        return service.getOrCreateAccount(userID);
    }

    @Operation(summary = "查询用户积分流水")
    @GetMapping("/ledger/{userID}")
    public List<PointsLedger> listLedger(
            @PathVariable Long userID,
            @RequestParam(required = false) Long operatorID) {
        if (currentPrincipal.isAdmin()) {
            currentPrincipal.requireAdminID();
        } else {
            delegationService.ensureSelfOrDelegated(
                    userID,
                    currentPrincipal.requireResidentID(),
                    "POINTS");
        }
        return service.listLedger(userID);
    }
}
