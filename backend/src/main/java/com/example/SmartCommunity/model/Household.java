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
@Table(name = "Household", schema = "smart_community")
public class Household {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HouseholdID", nullable = false)
    private Long id;

    @Column(name = "AreaID")
    private Long areaID;

    @Column(name = "HouseID")
    private Long houseID;

    @Column(name = "BuildingName", nullable = false, length = 128)
    private String buildingName;

    @Column(name = "UnitName", nullable = false, length = 64)
    private String unitName;

    @Column(name = "RoomNumber", nullable = false, length = 64)
    private String roomNumber;

    @Column(name = "OwnerUserID")
    private Long ownerUserID;

    @Column(name = "CreatedAt", nullable = false)
    private Instant createdAt;

    @PrePersist
    void initializeCreatedAt() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
