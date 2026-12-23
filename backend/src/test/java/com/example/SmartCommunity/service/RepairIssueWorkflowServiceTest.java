package com.example.SmartCommunity.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.SmartCommunity.dto.RepairIssueStatusUpdateRequest;
import com.example.SmartCommunity.model.RepairIssue;
import com.example.SmartCommunity.model.RepairIssueStatusLog;
import com.example.SmartCommunity.repository.RepairIssueRepository;
import com.example.SmartCommunity.repository.RepairIssueStatusLogRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class RepairIssueWorkflowServiceTest {

    @Mock
    private RepairIssueRepository issueRepository;

    @Mock
    private RepairIssueStatusLogRepository logRepository;

    @Mock
    private PointsService pointsService;

    @Mock
    private NotificationMessageService notificationService;

    @Mock
    private OperationAuditLogService auditLogService;

    @Mock
    private FamilyDelegationService familyDelegationService;

    private RepairIssueWorkflowService service;

    @BeforeEach
    void setUp() {
        service = new RepairIssueWorkflowService(
                issueRepository,
                logRepository,
                pointsService,
                notificationService,
                auditLogService,
                familyDelegationService);
    }

    @Test
    void transitionsPendingIssueToInProgressAndWritesHistory() {
        RepairIssue issue = issue("pending");
        when(issueRepository.findByIdForUpdate(1)).thenReturn(Optional.of(issue));
        when(issueRepository.save(issue)).thenReturn(issue);

        RepairIssue changed = service.changeStatus(1L, update("IN_PROGRESS"));

        assertEquals("InProgress", changed.getRepairIssueStatus());
        verify(logRepository).existsByRepairIssueID(1L);
        verify(logRepository, org.mockito.Mockito.times(2)).save(any(RepairIssueStatusLog.class));
    }

    @Test
    void rejectsInvalidTransition() {
        RepairIssue issue = issue("Resolved");
        when(issueRepository.findByIdForUpdate(1)).thenReturn(Optional.of(issue));

        assertThrows(ResponseStatusException.class,
                () -> service.changeStatus(1L, update("InProgress")));
    }

    @Test
    void awardsPointsWhenResidentConfirmsResolved() {
        RepairIssue issue = issue("WaitingConfirm");
        issue.setRepairIssueTitle("路灯损坏");
        when(issueRepository.findByIdForUpdate(1)).thenReturn(Optional.of(issue));
        when(issueRepository.save(issue)).thenReturn(issue);

        RepairIssue changed = service.changeStatus(1L, update("Resolved"));

        assertEquals("Resolved", changed.getRepairIssueStatus());
        verify(pointsService).earnOnce(10L, 10, "REPAIR_ISSUE_CONFIRM", 1L, "有效随手拍工单确认完成：路灯损坏");
    }

    private RepairIssue issue(String status) {
        RepairIssue issue = new RepairIssue();
        issue.setId(1L);
        issue.setResidentID(10L);
        issue.setRepairIssueStatus(status);
        return issue;
    }

    private RepairIssueStatusUpdateRequest update(String status) {
        RepairIssueStatusUpdateRequest request = new RepairIssueStatusUpdateRequest();
        request.setStatus(status);
        request.setOperatorID(20L);
        request.setRemark("测试流转");
        return request;
    }
}
