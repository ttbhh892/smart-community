package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.dto.HouseholdMemberRequest;
import com.example.SmartCommunity.model.HouseholdMember;
import com.example.SmartCommunity.service.FamilyDelegationService;
import com.example.SmartCommunity.service.HouseholdService;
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

@Tag(name = "家庭档案")
@RestController
@RequestMapping("/api/households")
public class HouseholdController {

    private final HouseholdService service;
    private final FamilyDelegationService delegationService;
    private final CurrentPrincipal currentPrincipal;

    public HouseholdController(
            HouseholdService service,
            FamilyDelegationService delegationService,
            CurrentPrincipal currentPrincipal) {
        this.service = service;
        this.delegationService = delegationService;
        this.currentPrincipal = currentPrincipal;
    }

    @Operation(summary = "查询我的家庭档案")
    @GetMapping("/mine")
    public List<HouseholdMember> mine(
            @RequestParam Long userID,
            @RequestParam(required = false) Long operatorID) {
        if (currentPrincipal.isAdmin()) {
            currentPrincipal.requireAdminID();
        } else {
            delegationService.ensureSelfOrDelegated(
                    userID,
                    currentPrincipal.requireResidentID(),
                    "HOUSEHOLD");
        }
        return service.listMyHouseholds(userID);
    }

    @Operation(summary = "查询家庭成员")
    @GetMapping("/{id}/members")
    public List<HouseholdMember> listMembers(
            @PathVariable Long id,
            @RequestParam(required = false) Long actingUserID,
            @RequestParam(required = false) Long operatorID) {
        if (currentPrincipal.isAdmin()) {
            currentPrincipal.requireAdminID();
        } else {
            Long targetUserID = actingUserID == null
                    ? currentPrincipal.requireResidentID()
                    : actingUserID;
            delegationService.ensureSelfOrDelegated(
                    targetUserID,
                    currentPrincipal.requireResidentID(),
                    "HOUSEHOLD");
            service.ensureUserBelongsToHousehold(id, targetUserID);
        }
        return service.listMembers(id);
    }

    @Operation(summary = "业主添加家庭成员")
    @PostMapping("/{id}/members")
    public HouseholdMember addMember(
            @PathVariable Long id,
            @Valid @RequestBody HouseholdMemberRequest request) {
        request.setOperatorID(currentPrincipal.requireResidentID());
        return service.addMember(id, request);
    }

    @Operation(summary = "业主撤销家庭成员")
    @DeleteMapping("/{id}/members/{memberID}")
    public HouseholdMember revokeMember(
            @PathVariable Long id,
            @PathVariable Long memberID,
            @RequestParam Long operatorID) {
        return service.revokeMember(id, memberID, currentPrincipal.requireResidentID());
    }
}
