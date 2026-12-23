package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.dto.HouseBindingApplicationRequest;
import com.example.SmartCommunity.dto.HouseBindingReviewRequest;
import com.example.SmartCommunity.model.HouseBindingApplication;
import com.example.SmartCommunity.model.HouseBindingStatus;
import com.example.SmartCommunity.service.HouseBindingApplicationService;
import com.example.SmartCommunity.security.CurrentPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "居民房屋绑定")
@RestController
@RequestMapping("/api/house-bindings")
public class HouseBindingApplicationController {

    private final HouseBindingApplicationService service;
    private final CurrentPrincipal currentPrincipal;

    public HouseBindingApplicationController(
            HouseBindingApplicationService service,
            CurrentPrincipal currentPrincipal) {
        this.service = service;
        this.currentPrincipal = currentPrincipal;
    }

    @Operation(summary = "居民提交房屋绑定申请")
    @PostMapping
    public ResponseEntity<HouseBindingApplication> submit(
            @Valid @RequestBody HouseBindingApplicationRequest request) {
        request.setResidentID(currentPrincipal.requireResidentID());
        return ResponseEntity.status(HttpStatus.CREATED).body(service.submit(request));
    }

    @Operation(summary = "查询房屋绑定申请")
    @GetMapping
    public List<HouseBindingApplication> list(
            @RequestParam(required = false) Long residentID,
            @RequestParam(required = false) HouseBindingStatus status) {
        if (currentPrincipal.isResident()) {
            residentID = currentPrincipal.requireResidentID();
        } else {
            currentPrincipal.requireAdminID();
        }
        return service.list(residentID, status);
    }

    @Operation(summary = "物业审核房屋绑定申请")
    @PatchMapping("/{id}/review")
    public HouseBindingApplication review(
            @PathVariable Long id,
            @Valid @RequestBody HouseBindingReviewRequest request) {
        request.setReviewerID(currentPrincipal.requireAdminID());
        return service.review(id, request);
    }
}
