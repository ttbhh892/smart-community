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
@Table(name = "HouseholdMember", schema = "smart_community")
public class HouseholdMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MemberID", nullable = false)
    private Long id;

    @Column(name = "HouseholdID", nullable = false)
    private Long householdID;

    @Column(name = "UserID", nullable = false)
    private Long userID;

    @Column(name = "Relation", length = 64)
    private String relation;

    @Enumerated(EnumType.STRING)
    @Column(name = "HouseholdRole", nullable = false, length = 32)
    private HouseholdRole householdRole;

    @Column(name = "Active", nullable = false)
    private Boolean active;

    @Column(name = "CreatedAt", nullable = false)
    private Instant createdAt;

    @Column(name = "RevokedAt")
    private Instant revokedAt;

    @PrePersist
    void initializeDefaults() {
        if (active == null) {
            active = true;
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
