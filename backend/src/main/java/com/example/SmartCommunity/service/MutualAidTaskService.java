package com.example.SmartCommunity.service;

import com.example.SmartCommunity.dto.MutualAidActionRequest;
import com.example.SmartCommunity.dto.MutualAidTaskRequest;
import com.example.SmartCommunity.model.MutualAidTask;
import com.example.SmartCommunity.model.MutualAidTaskStatus;
import com.example.SmartCommunity.repository.MutualAidTaskRepository;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class MutualAidTaskService {

    private static final Set<String> ALLOWED_CATEGORIES = Set.of(
            "代取快递",
            "代买生活用品",
            "陪同办事",
            "简单维修",
            "宠物代遛",
            "作业辅导",
            "闲置赠送");

    private final MutualAidTaskRepository taskRepository;
    private final PointsService pointsService;
    private final NotificationMessageService notificationService;
    private final OperationAuditLogService auditLogService;

    public MutualAidTaskService(
            MutualAidTaskRepository taskRepository,
            PointsService pointsService,
            NotificationMessageService notificationService,
            OperationAuditLogService auditLogService) {
        this.taskRepository = taskRepository;
        this.pointsService = pointsService;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    public MutualAidTask publish(MutualAidTaskRequest request) {
        String category = request.getCategory().trim();
        if (!ALLOWED_CATEGORIES.contains(category)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "互助类型不在白名单内，医疗护理、资金代管、未成年人单独陪护等高风险服务默认禁用");
        }
        MutualAidTask task = new MutualAidTask();
        task.setPublisherID(request.getPublisherID());
        task.setAreaID(request.getAreaID());
        task.setCategory(category);
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription().trim());
        task.setServiceAddress(request.getServiceAddress());
        task.setPointsReward(request.getPointsReward());
        task.setStatus(MutualAidTaskStatus.PUBLISHED);
        task.setCreatedAt(Instant.now());
        MutualAidTask saved = taskRepository.save(task);
        auditLogService.record(
                saved.getPublisherID(),
                "PUBLISH",
                "MUTUAL_AID_TASK",
                saved.getId(),
                null,
                saved.getStatus().name(),
                saved.getTitle());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<MutualAidTask> list(MutualAidTaskStatus status, Long publisherID) {
        if (publisherID != null) {
            return taskRepository.findAllByPublisherIDOrderByCreatedAtDesc(publisherID);
        }
        if (status != null) {
            return taskRepository.findAllByStatusOrderByCreatedAtDesc(status);
        }
        return taskRepository.findAllByOrderByCreatedAtDesc();
    }

    public MutualAidTask accept(Long taskID, MutualAidActionRequest request) {
        MutualAidTask task = getTask(taskID);
        if (task.getStatus() != MutualAidTaskStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "只有已发布的互助任务可以接单");
        }
        Long helperID = request.getHelperID() != null ? request.getHelperID() : request.getOperatorID();
        if (helperID == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "接单人不能为空");
        }
        if (helperID.equals(task.getPublisherID())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "发布人不能接自己的任务");
        }
        task.setHelperID(helperID);
        task.setStatus(MutualAidTaskStatus.ACCEPTED);
        task.setAcceptedAt(Instant.now());
        MutualAidTask saved = taskRepository.save(task);
        notificationService.notify(
                task.getPublisherID(),
                "MUTUAL_AID_ACCEPTED",
                "邻里互助已被接单",
                "你的互助任务“" + task.getTitle() + "”已被接单",
                "MUTUAL_AID_TASK",
                task.getId());
        auditLogService.record(
                helperID,
                "ACCEPT",
                "MUTUAL_AID_TASK",
                task.getId(),
                "PUBLISHED",
                "ACCEPTED",
                request.getRemark());
        return saved;
    }

    public MutualAidTask complete(Long taskID, MutualAidActionRequest request) {
        MutualAidTask task = getTask(taskID);
        if (task.getStatus() != MutualAidTaskStatus.ACCEPTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "只有已接单的互助任务可以标记完成");
        }
        if (request.getOperatorID() == null || !request.getOperatorID().equals(task.getHelperID())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有接单服务者可以标记任务完成");
        }
        task.setProofUrl(request.getProofUrl());
        task.setStatus(MutualAidTaskStatus.COMPLETED);
        task.setCompletedAt(Instant.now());
        MutualAidTask saved = taskRepository.save(task);
        notificationService.notify(
                task.getPublisherID(),
                "MUTUAL_AID_COMPLETED",
                "邻里互助待确认",
                "互助任务“" + task.getTitle() + "”已完成，请确认",
                "MUTUAL_AID_TASK",
                task.getId());
        auditLogService.record(
                request.getOperatorID(),
                "COMPLETE",
                "MUTUAL_AID_TASK",
                task.getId(),
                "ACCEPTED",
                "COMPLETED",
                request.getRemark());
        return saved;
    }

    public MutualAidTask confirm(Long taskID, MutualAidActionRequest request) {
        MutualAidTask task = getTask(taskID);
        if (task.getStatus() != MutualAidTaskStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "只有待确认的互助任务可以确认");
        }
        if (request.getOperatorID() == null || !request.getOperatorID().equals(task.getPublisherID())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有任务发布人可以确认完成并发放积分");
        }
        if (task.getHelperID() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "任务缺少服务者，无法发放积分");
        }
        task.setStatus(MutualAidTaskStatus.CONFIRMED);
        task.setConfirmedAt(Instant.now());
        MutualAidTask saved = taskRepository.save(task);
        pointsService.earnOnce(
                task.getHelperID(),
                task.getPointsReward(),
                "MUTUAL_AID_TASK",
                task.getId(),
                "完成邻里互助任务：" + task.getTitle());
        notificationService.notify(
                task.getHelperID(),
                "MUTUAL_AID_CONFIRMED",
                "邻里互助已确认",
                "互助任务“" + task.getTitle() + "”已确认，积分已发放",
                "MUTUAL_AID_TASK",
                task.getId());
        auditLogService.record(
                request.getOperatorID(),
                "CONFIRM",
                "MUTUAL_AID_TASK",
                task.getId(),
                "COMPLETED",
                "CONFIRMED",
                request.getRemark());
        return saved;
    }

    public MutualAidTask cancel(Long taskID, MutualAidActionRequest request) {
        MutualAidTask task = getTask(taskID);
        if (task.getStatus() == MutualAidTaskStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "已确认完成的任务不能取消");
        }
        if (request.getOperatorID() == null
                || (!request.getOperatorID().equals(task.getPublisherID())
                && !request.getOperatorID().equals(task.getHelperID()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有任务发布人或服务者可以取消任务");
        }
        task.setStatus(MutualAidTaskStatus.CANCELLED);
        MutualAidTask saved = taskRepository.save(task);
        if (task.getHelperID() != null) {
            notificationService.notify(
                    task.getHelperID(),
                    "MUTUAL_AID_CANCELLED",
                    "邻里互助已取消",
                    "互助任务“" + task.getTitle() + "”已取消",
                    "MUTUAL_AID_TASK",
                    task.getId());
        }
        auditLogService.record(
                request.getOperatorID(),
                "CANCEL",
                "MUTUAL_AID_TASK",
                task.getId(),
                null,
                "CANCELLED",
                request.getRemark());
        return saved;
    }

    private MutualAidTask getTask(Long taskID) {
        return taskRepository.findByIdForUpdate(taskID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "互助任务不存在"));
    }
}
