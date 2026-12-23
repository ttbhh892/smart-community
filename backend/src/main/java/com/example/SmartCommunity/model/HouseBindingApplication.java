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
@Table(name = "HouseBindingApplication", schema = "smart_community")
public class HouseBindingApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ApplicationID", nullable = false)
    private Long id;

    @Column(name = "ResidentID", nullable = false)
    private Long residentID;

    @Column(name = "HouseID")
    private Long houseID;

    @Column(name = "AreaID")
    private Long areaID;

    @Column(name = "BuildingName", nullable = false, length = 128)
    private String buildingName;

    @Column(name = "UnitName", nullable = false, length = 64)
    private String unitName;

    @Column(name = "RoomNumber", nullable = false, length = 64)
    private String roomNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "HouseholdRole", nullable = false, length = 32)
    private HouseholdRole householdRole;

    @Column(name = "ProofUrl", length = 512)
    private String proofUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "Status", nullable = false, length = 32)
    private HouseBindingStatus status;

    @Column(name = "ReviewRemark", length = 512)
    private String reviewRemark;

    @Column(name = "ReviewerID")
    private Long reviewerID;

    @Column(name = "CreatedAt", nullable = false)
    private Instant createdAt;

    @Column(name = "ReviewedAt")
    private Instant reviewedAt;

    @PrePersist
    void initializeDefaults() {
        if (status == null) {
            status = HouseBindingStatus.PENDING;
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
