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
@Table(name = "RepairIssueStatusLog", schema = "smart_community")
public class RepairIssueStatusLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LogID", nullable = false)
    private Long id;

    @Column(name = "RepairIssueID", nullable = false)
    private Long repairIssueID;

    @Column(name = "FromStatus", length = 32)
    private String fromStatus;

    @Column(name = "ToStatus", nullable = false, length = 32)
    private String toStatus;

    @Column(name = "OperatorID")
    private Long operatorID;

    @Column(name = "Remark", length = 512)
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
