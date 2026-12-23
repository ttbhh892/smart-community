package com.example.SmartCommunity.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "PointsLedger",
        schema = "smart_community",
        uniqueConstraints = @UniqueConstraint(
                name = "UK_POINTS_LEDGER_BIZ",
                columnNames = {"UserID", "BizType", "BizID"}))
public class PointsLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LedgerID", nullable = false)
    private Long id;

    @Column(name = "UserID", nullable = false)
    private Long userID;

    @Enumerated(EnumType.STRING)
    @Column(name = "LedgerType", nullable = false, length = 32)
    private PointsLedgerType ledgerType;

    @Column(name = "ChangeAmount", nullable = false)
    private Integer changeAmount;

    @Column(name = "BalanceAfter", nullable = false)
    private Integer balanceAfter;

    @Column(name = "BizType", nullable = false, length = 64)
    private String bizType;

    @Column(name = "BizID", nullable = false)
    private Long bizID;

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
