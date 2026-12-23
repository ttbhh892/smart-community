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
@Table(name = "PrivacyConsent", schema = "smart_community")
public class PrivacyConsent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ConsentID", nullable = false)
    private Long id;

    @Column(name = "UserID", nullable = false)
    private Long userID;

    @Column(name = "ConsentType", nullable = false, length = 64)
    private String consentType;

    @Column(name = "Version", nullable = false, length = 32)
    private String version;

    @Column(name = "Granted", nullable = false)
    private Boolean granted;

    @Column(name = "GrantedAt")
    private Instant grantedAt;

    @Column(name = "RevokedAt")
    private Instant revokedAt;

    @Column(name = "CreatedAt", nullable = false)
    private Instant createdAt;

    @PrePersist
    void initializeDefaults() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
