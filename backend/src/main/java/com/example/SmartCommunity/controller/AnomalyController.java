package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.dto.AnomalyDTO;
import com.example.SmartCommunity.security.CurrentPrincipal;
import com.example.SmartCommunity.service.AnomalyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Tag(name = "异常事件接口")
@RestController
@RequestMapping("/anomaly")
public class AnomalyController {

    @Autowired
    private AnomalyService anomalyService;

    @Autowired
    private CurrentPrincipal currentPrincipal;

    @Operation(summary = "获取全部异常事件", description = "查询所有异常事件列表")
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> list() {
        currentPrincipal.requireAdminID();
        Map<String, Object> result = anomalyService.getAllAnomalies();
        return ResponseEntity.status((Integer) result.get("code")).body(result);
    }

    @Operation(summary = "新增异常事件", description = "添加一条新的异常事件记录")
    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> add(
            @RequestPart("anomaly") AnomalyDTO anomalyDTO,
            @RequestPart(value = "image", required = false) MultipartFile imageFile) {
        currentPrincipal.requireAdminID();
        Map<String, Object> result = anomalyService.addAnomaly(anomalyDTO, imageFile);
        return ResponseEntity.status((Integer) result.get("code")).body(result);
    }

    @Operation(summary = "编辑异常事件", description = "根据事件编号修改异常事件记录")
    @PutMapping("/update")
    public ResponseEntity<Map<String, Object>> update(
            @RequestPart("anomaly") AnomalyDTO anomalyDTO,
            @RequestPart(value = "image", required = false) MultipartFile imageFile) {
        currentPrincipal.requireAdminID();
        String eventId = anomalyDTO.getEventId();
        Map<String, Object> result = anomalyService.updateAnomaly(eventId, anomalyDTO, imageFile);
        return ResponseEntity.status((Integer) result.get("code")).body(result);
    }

    @Operation(summary = "删除异常事件", description = "根据事件编号删除异常事件记录")
    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, Object>> delete(@RequestBody Map<String, String> requestBody) {
        currentPrincipal.requireAdminID();
        String eventId = requestBody.get("eventId");
        Map<String, Object> result = anomalyService.deleteAnomaly(eventId);
        return ResponseEntity.status((Integer) result.get("code")).body(result);
    }
}
