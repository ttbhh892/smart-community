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
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "RewardRedemption", schema = "smart_community")
public class RewardRedemption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RedemptionID", nullable = false)
    private Long id;

    @Column(name = "UserID", nullable = false)
    private Long userID;

    @Column(name = "RewardID", nullable = false)
    private Long rewardID;

    @Column(name = "RequestID", nullable = false, length = 64)
    private String requestID;

    @Column(name = "PointsSpent", nullable = false)
    private Integer pointsSpent;

    @Enumerated(EnumType.STRING)
    @Column(name = "Status", nullable = false, length = 32)
    private RewardRedemptionStatus status;

    @Column(name = "VerificationCode", nullable = false, length = 32)
    private String verificationCode;

    @Column(name = "CreatedAt", nullable = false)
    private Instant createdAt;

    @PrePersist
    void initializeDefaults() {
        if (status == null) {
            status = RewardRedemptionStatus.REDEEMED;
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
