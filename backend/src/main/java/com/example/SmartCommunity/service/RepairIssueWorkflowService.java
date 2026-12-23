package com.example.SmartCommunity.service;

import com.example.SmartCommunity.dto.RepairIssueStatusUpdateRequest;
import com.example.SmartCommunity.model.RepairIssue;
import com.example.SmartCommunity.model.RepairIssueStatusLog;
import com.example.SmartCommunity.repository.RepairIssueRepository;
import com.example.SmartCommunity.repository.RepairIssueStatusLogRepository;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class RepairIssueWorkflowService {

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS = Map.of(
            "Pending", Set.of("InProgress", "Rejected"),
            "InProgress", Set.of("WaitingConfirm", "Failed"),
            "WaitingConfirm", Set.of("Resolved", "Reopened"),
            "Reopened", Set.of("InProgress"),
            "Failed", Set.of("InProgress"),
            "Rejected", Set.of(),
            "Resolved", Set.of());

    private static final Map<String, String> STATUS_NAMES = Map.ofEntries(
            Map.entry("pending", "Pending"),
            Map.entry("inprogress", "InProgress"),
            Map.entry("waitingconfirm", "WaitingConfirm"),
            Map.entry("resolved", "Resolved"),
            Map.entry("reopened", "Reopened"),
            Map.entry("failed", "Failed"),
            Map.entry("rejected", "Rejected"));

    private final RepairIssueRepository repairIssueRepository;
    private final RepairIssueStatusLogRepository statusLogRepository;
    private final PointsService pointsService;
    private final NotificationMessageService notificationService;
    private final OperationAuditLogService auditLogService;
    private final FamilyDelegationService familyDelegationService;

    public RepairIssueWorkflowService(
            RepairIssueRepository repairIssueRepository,
            RepairIssueStatusLogRepository statusLogRepository,
            PointsService pointsService,
            NotificationMessageService notificationService,
            OperationAuditLogService auditLogService,
            FamilyDelegationService familyDelegationService) {
        this.repairIssueRepository = repairIssueRepository;
        this.statusLogRepository = statusLogRepository;
        this.pointsService = pointsService;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
        this.familyDelegationService = familyDelegationService;
    }

    public RepairIssue changeStatus(Long issueID, RepairIssueStatusUpdateRequest request) {
        RepairIssue issue = repairIssueRepository.findByIdForUpdate(Math.toIntExact(issueID))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "报修工单不存在"));

        String fromStatus = normalizeStatus(issue.getRepairIssueStatus());
        String toStatus = normalizeStatus(request.getStatus());
        if (fromStatus.equals(toStatus)) {
            return issue;
        }
        if (!ALLOWED_TRANSITIONS.getOrDefault(fromStatus, Set.of()).contains(toStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "不允许从 " + fromStatus + " 变更为 " + toStatus);
        }
        if ("WaitingConfirm".equals(fromStatus)
                && Set.of("Resolved", "Reopened").contains(toStatus)
        ) {
            familyDelegationService.ensureSelfOrDelegated(issue.getResidentID(), request.getOperatorID(), "REPAIR");
        }

        if (!statusLogRepository.existsByRepairIssueID(issueID)) {
            statusLogRepository.save(createLog(
                    issueID,
                    null,
                    fromStatus,
                    issue.getResidentID(),
                    "工单初始状态"));
        }

        issue.setRepairIssueStatus(toStatus);
        RepairIssue saved = repairIssueRepository.save(issue);
        statusLogRepository.save(createLog(
                issueID,
                fromStatus,
                toStatus,
                request.getOperatorID(),
                request.getRemark()));
        notificationService.notify(
                issue.getResidentID(),
                "REPAIR_STATUS_CHANGED",
                "随手拍工单状态更新",
                "你的工单“" + issue.getRepairIssueTitle() + "”状态已变更为：" + toStatus,
                "REPAIR_ISSUE",
                issueID);
        auditLogService.record(
                request.getOperatorID(),
                "CHANGE_STATUS",
                "REPAIR_ISSUE",
                issueID,
                fromStatus,
                toStatus,
                request.getRemark());
        if ("WaitingConfirm".equals(fromStatus) && "Resolved".equals(toStatus)) {
            pointsService.earnOnce(
                    issue.getResidentID(),
                    10,
                    "REPAIR_ISSUE_CONFIRM",
                    issueID,
                    "有效随手拍工单确认完成：" + issue.getRepairIssueTitle());
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public List<RepairIssueStatusLog> getHistory(Long issueID) {
        if (!repairIssueRepository.existsById(Math.toIntExact(issueID))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "报修工单不存在");
        }
        return statusLogRepository.findAllByRepairIssueIDOrderByCreatedAtAsc(issueID);
    }

    private String normalizeStatus(String status) {
        if (status == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "工单状态不能为空");
        }
        String key = status.replace("_", "").replace("-", "")
                .toLowerCase(Locale.ROOT).trim();
        String normalized = STATUS_NAMES.get(key);
        if (normalized == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "未知的工单状态: " + status);
        }
        return normalized;
    }

    private RepairIssueStatusLog createLog(
            Long issueID,
            String fromStatus,
            String toStatus,
            Long operatorID,
            String remark) {
        RepairIssueStatusLog log = new RepairIssueStatusLog();
        log.setRepairIssueID(issueID);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOperatorID(operatorID);
        log.setRemark(remark);
        log.setCreatedAt(Instant.now());
        return log;
    }
}
