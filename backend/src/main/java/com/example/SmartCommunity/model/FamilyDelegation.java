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
@Table(name = "FamilyDelegation", schema = "smart_community")
public class FamilyDelegation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DelegationID", nullable = false)
    private Long id;

    @Column(name = "GrantorID", nullable = false)
    private Long grantorID;

    @Column(name = "GranteeID", nullable = false)
    private Long granteeID;

    @Column(name = "Scopes", nullable = false, length = 256)
    private String scopes;

    @Enumerated(EnumType.STRING)
    @Column(name = "Status", nullable = false, length = 32)
    private FamilyDelegationStatus status;

    @Column(name = "ExpiresAt")
    private Instant expiresAt;

    @Column(name = "CreatedAt", nullable = false)
    private Instant createdAt;

    @Column(name = "RevokedAt")
    private Instant revokedAt;

    @PrePersist
    void initializeDefaults() {
        if (status == null) {
            status = FamilyDelegationStatus.ACTIVE;
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
