package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.model.OperationAuditLog;
import com.example.SmartCommunity.service.OperationAuditLogService;
import com.example.SmartCommunity.security.CurrentPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "操作审计")
@RestController
@RequestMapping("/api/audit-logs")
public class OperationAuditLogController {

    private final OperationAuditLogService service;
    private final CurrentPrincipal currentPrincipal;

    public OperationAuditLogController(OperationAuditLogService service, CurrentPrincipal currentPrincipal) {
        this.service = service;
        this.currentPrincipal = currentPrincipal;
    }

    @Operation(summary = "查询操作审计日志")
    @GetMapping
    public List<OperationAuditLog> list(
            @RequestParam(required = false) Long operatorID,
            @RequestParam(required = false) String bizType,
            @RequestParam(required = false) Long bizID) {
        currentPrincipal.requireAdminID();
        return service.list(operatorID, bizType, bizID);
    }
}
