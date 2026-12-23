package com.example.SmartCommunity.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "OperationAuditLog", schema = "smart_community")
public class OperationAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AuditID", nullable = false)
    private Long id;

    @Column(name = "OperatorID")
    private Long operatorID;

    @Column(name = "ActionType", nullable = false, length = 64)
    private String actionType;

    @Column(name = "BizType", nullable = false, length = 64)
    private String bizType;

    @Column(name = "BizID")
    private Long bizID;

    @Column(name = "BeforeState", length = 128)
    private String beforeState;

    @Column(name = "AfterState", length = 128)
    private String afterState;

    @Column(name = "Remark", length = 1024)
    private String remark;

    @Column(name = "CreatedAt", nullable = false)
    private Instant createdAt;

    @PrePersist
    void initializeCreatedAt() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
