package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.dto.MutualAidActionRequest;
import com.example.SmartCommunity.dto.MutualAidTaskRequest;
import com.example.SmartCommunity.model.MutualAidTask;
import com.example.SmartCommunity.model.MutualAidTaskStatus;
import com.example.SmartCommunity.service.MutualAidTaskService;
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

@Tag(name = "邻里互助")
@RestController
@RequestMapping("/api/mutual-aid/tasks")
public class MutualAidTaskController {

    private final MutualAidTaskService service;
    private final CurrentPrincipal currentPrincipal;

    public MutualAidTaskController(MutualAidTaskService service, CurrentPrincipal currentPrincipal) {
        this.service = service;
        this.currentPrincipal = currentPrincipal;
    }

    @Operation(summary = "发布邻里互助任务")
    @PostMapping
    public ResponseEntity<MutualAidTask> publish(@Valid @RequestBody MutualAidTaskRequest request) {
        request.setPublisherID(currentPrincipal.requireResidentID());
        return ResponseEntity.status(HttpStatus.CREATED).body(service.publish(request));
    }

    @Operation(summary = "查询邻里互助任务")
    @GetMapping
    public List<MutualAidTask> list(
            @RequestParam(required = false) MutualAidTaskStatus status,
            @RequestParam(required = false) Long publisherID) {
        return service.list(status, publisherID);
    }

    @Operation(summary = "接单邻里互助任务")
    @PatchMapping("/{id}/accept")
    public MutualAidTask accept(
            @PathVariable Long id,
            @Valid @RequestBody MutualAidActionRequest request) {
        Long residentID = currentPrincipal.requireResidentID();
        request.setOperatorID(residentID);
        request.setHelperID(residentID);
        return service.accept(id, request);
    }

    @Operation(summary = "标记互助任务已完成")
    @PatchMapping("/{id}/complete")
    public MutualAidTask complete(
            @PathVariable Long id,
            @Valid @RequestBody MutualAidActionRequest request) {
        request.setOperatorID(currentPrincipal.requireResidentID());
        return service.complete(id, request);
    }

    @Operation(summary = "确认互助任务并发放积分")
    @PatchMapping("/{id}/confirm")
    public MutualAidTask confirm(
            @PathVariable Long id,
            @Valid @RequestBody MutualAidActionRequest request) {
        request.setOperatorID(currentPrincipal.requireResidentID());
        return service.confirm(id, request);
    }

    @Operation(summary = "取消邻里互助任务")
    @PatchMapping("/{id}/cancel")
    public MutualAidTask cancel(
            @PathVariable Long id,
            @Valid @RequestBody MutualAidActionRequest request) {
        request.setOperatorID(currentPrincipal.requireResidentID());
        return service.cancel(id, request);
    }
}
