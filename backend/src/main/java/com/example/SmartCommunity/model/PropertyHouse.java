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
@Table(name = "PropertyHouse", schema = "smart_community")
public class PropertyHouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HouseID", nullable = false)
    private Long id;

    @Column(name = "AreaID")
    private Long areaID;

    @Column(name = "BuildingName", nullable = false, length = 128)
    private String buildingName;

    @Column(name = "UnitName", nullable = false, length = 64)
    private String unitName;

    @Column(name = "RoomNumber", nullable = false, length = 64)
    private String roomNumber;

    @Column(name = "HouseType", length = 64)
    private String houseType;

    @Column(name = "Enabled", nullable = false)
    private Boolean enabled;

    @Column(name = "CreatedAt", nullable = false)
    private Instant createdAt;

    @Column(name = "UpdatedAt")
    private Instant updatedAt;

    @PrePersist
    void initializeDefaults() {
        if (enabled == null) {
            enabled = true;
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
