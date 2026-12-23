package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.model.AgentExecutionLog;
import com.example.SmartCommunity.repository.AgentExecutionLogRepository;
import com.example.SmartCommunity.security.CurrentPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Agent 可观测性")
@RestController
@RequestMapping("/api/agent")
public class AgentObservabilityController {
    private final AgentExecutionLogRepository repository;
    private final CurrentPrincipal currentPrincipal;

    public AgentObservabilityController(
            AgentExecutionLogRepository repository,
            CurrentPrincipal currentPrincipal) {
        this.repository = repository;
        this.currentPrincipal = currentPrincipal;
    }

    @Operation(summary = "管理员查询 Agent 最近运行轨迹")
    @GetMapping("/executions")
    public List<AgentExecutionLog> executions(@RequestParam(required = false) Long userID) {
        currentPrincipal.requireAdminID();
        return userID == null
                ? repository.findTop100ByOrderByCreatedAtDesc()
                : repository.findTop50ByUserIDOrderByCreatedAtDesc(userID);
    }

    @Operation(summary = "查询 Agent 能力与安全边界")
    @GetMapping("/capabilities")
    public AgentCapabilities capabilities() {
        currentPrincipal.requireResidentID();
        return new AgentCapabilities(
                List.of("社区知识检索", "本人积分查询", "本人报修查询", "本人房屋绑定查询", "本人未读消息查询", "可兑换权益查询"),
                List.of("不查询其他居民数据", "不直接执行兑换、删除、取消或确认完成", "高风险操作必须回到业务页面本人确认"));
    }

    public record AgentCapabilities(List<String> tools, List<String> safetyBoundaries) {}
}
