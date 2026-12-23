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
@Table(name = "RewardItem", schema = "smart_community")
public class RewardItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RewardID", nullable = false)
    private Long id;

    @Column(name = "RewardName", nullable = false, length = 128)
    private String rewardName;

    @Column(name = "Description", length = 512)
    private String description;

    @Column(name = "PointsPrice", nullable = false)
    private Integer pointsPrice;

    @Column(name = "Stock", nullable = false)
    private Integer stock;

    @Column(name = "Enabled", nullable = false)
    private Boolean enabled;

    @Column(name = "CreatedAt", nullable = false)
    private Instant createdAt;

    @PrePersist
    void initializeDefaults() {
        if (enabled == null) {
            enabled = true;
        }
        if (stock == null) {
            stock = 0;
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
