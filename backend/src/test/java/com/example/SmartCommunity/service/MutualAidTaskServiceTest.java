package com.example.SmartCommunity.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.SmartCommunity.dto.MutualAidActionRequest;
import com.example.SmartCommunity.model.MutualAidTask;
import com.example.SmartCommunity.model.MutualAidTaskStatus;
import com.example.SmartCommunity.repository.MutualAidTaskRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class MutualAidTaskServiceTest {

    @Mock
    private MutualAidTaskRepository taskRepository;
    @Mock
    private PointsService pointsService;
    @Mock
    private NotificationMessageService notificationService;
    @Mock
    private OperationAuditLogService auditLogService;

    private MutualAidTaskService service;

    @BeforeEach
    void setUp() {
        service = new MutualAidTaskService(
                taskRepository,
                pointsService,
                notificationService,
                auditLogService);
    }

    @Test
    void publisherConfirmationAwardsHelperExactlyOnce() {
        MutualAidTask task = completedTask();
        when(taskRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);

        MutualAidTask result = service.confirm(5L, action(10L));

        assertEquals(MutualAidTaskStatus.CONFIRMED, result.getStatus());
        verify(pointsService).earnOnce(20L, 30, "MUTUAL_AID_TASK", 5L, "完成邻里互助任务：代取药品");
    }

    @Test
    void repeatedConfirmationIsRejectedBeforePointsPosting() {
        MutualAidTask task = completedTask();
        task.setStatus(MutualAidTaskStatus.CONFIRMED);
        when(taskRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(task));

        assertThrows(ResponseStatusException.class, () -> service.confirm(5L, action(10L)));

        verify(pointsService, never()).earnOnce(20L, 30, "MUTUAL_AID_TASK", 5L, "完成邻里互助任务：代取药品");
    }

    @Test
    void nonPublisherCannotConfirmTask() {
        MutualAidTask task = completedTask();
        when(taskRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(task));

        assertThrows(ResponseStatusException.class, () -> service.confirm(5L, action(99L)));
        verify(pointsService, never()).earnOnce(20L, 30, "MUTUAL_AID_TASK", 5L, "完成邻里互助任务：代取药品");
    }

    private MutualAidTask completedTask() {
        MutualAidTask task = new MutualAidTask();
        task.setId(5L);
        task.setPublisherID(10L);
        task.setHelperID(20L);
        task.setTitle("代取药品");
        task.setPointsReward(30);
        task.setStatus(MutualAidTaskStatus.COMPLETED);
        return task;
    }

    private MutualAidActionRequest action(Long operatorID) {
        MutualAidActionRequest request = new MutualAidActionRequest();
        request.setOperatorID(operatorID);
        request.setRemark("验收测试");
        return request;
    }
}
