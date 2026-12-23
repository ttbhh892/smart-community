package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.model.NotificationMessage;
import com.example.SmartCommunity.service.FamilyDelegationService;
import com.example.SmartCommunity.service.NotificationMessageService;
import com.example.SmartCommunity.security.CurrentPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "消息通知")
@RestController
@RequestMapping("/api/notifications")
public class NotificationMessageController {

    private final NotificationMessageService service;
    private final FamilyDelegationService delegationService;
    private final CurrentPrincipal currentPrincipal;

    public NotificationMessageController(
            NotificationMessageService service,
            FamilyDelegationService delegationService,
            CurrentPrincipal currentPrincipal) {
        this.service = service;
        this.delegationService = delegationService;
        this.currentPrincipal = currentPrincipal;
    }

    @Operation(summary = "查询用户消息")
    @GetMapping
    public List<NotificationMessage> list(
            @RequestParam Long receiverID,
            @RequestParam(required = false) Long operatorID) {
        if (currentPrincipal.isAdmin()) {
            currentPrincipal.requireAdminID();
        } else {
            delegationService.ensureSelfOrDelegated(
                    receiverID,
                    currentPrincipal.requireResidentID(),
                    "NOTIFICATION");
        }
        return service.list(receiverID);
    }

    @Operation(summary = "查询未读消息数量")
    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount(
            @RequestParam Long receiverID,
            @RequestParam(required = false) Long operatorID) {
        if (currentPrincipal.isAdmin()) {
            currentPrincipal.requireAdminID();
        } else {
            delegationService.ensureSelfOrDelegated(
                    receiverID,
                    currentPrincipal.requireResidentID(),
                    "NOTIFICATION");
        }
        return Map.of("count", service.unreadCount(receiverID));
    }

    @Operation(summary = "标记消息已读")
    @PatchMapping("/{id}/read")
    public NotificationMessage markRead(@PathVariable Long id, @RequestParam Long operatorID) {
        return service.markRead(id, currentPrincipal.requireResidentID(), delegationService);
    }
}
