package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.OperationAuditLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperationAuditLogRepository extends JpaRepository<OperationAuditLog, Long> {

    List<OperationAuditLog> findAllByOperatorIDOrderByCreatedAtDesc(Long operatorID);

    List<OperationAuditLog> findAllByBizTypeAndBizIDOrderByCreatedAtDesc(String bizType, Long bizID);

    List<OperationAuditLog> findAllByOrderByCreatedAtDesc();
}
