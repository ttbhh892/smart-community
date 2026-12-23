package com.example.SmartCommunity.service;

import com.example.SmartCommunity.model.OperationAuditLog;
import com.example.SmartCommunity.repository.OperationAuditLogRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OperationAuditLogService {

    private final OperationAuditLogRepository repository;

    public OperationAuditLogService(OperationAuditLogRepository repository) {
        this.repository = repository;
    }

    public OperationAuditLog record(
            Long operatorID,
            String actionType,
            String bizType,
            Long bizID,
            String beforeState,
            String afterState,
            String remark) {
        OperationAuditLog log = new OperationAuditLog();
        log.setOperatorID(operatorID);
        log.setActionType(actionType);
        log.setBizType(bizType);
        log.setBizID(bizID);
        log.setBeforeState(beforeState);
        log.setAfterState(afterState);
        log.setRemark(remark);
        log.setCreatedAt(Instant.now());
        return repository.save(log);
    }

    @Transactional(readOnly = true)
    public List<OperationAuditLog> list(Long operatorID, String bizType, Long bizID) {
        if (operatorID != null) {
            return repository.findAllByOperatorIDOrderByCreatedAtDesc(operatorID);
        }
        if (bizType != null && bizID != null) {
            return repository.findAllByBizTypeAndBizIDOrderByCreatedAtDesc(bizType, bizID);
        }
        return repository.findAllByOrderByCreatedAtDesc();
    }
}
