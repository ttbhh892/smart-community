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
@Table(name = "MutualAidTask", schema = "smart_community")
public class MutualAidTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TaskID", nullable = false)
    private Long id;

    @Column(name = "PublisherID", nullable = false)
    private Long publisherID;

    @Column(name = "HelperID")
    private Long helperID;

    @Column(name = "AreaID")
    private Long areaID;

    @Column(name = "Category", nullable = false, length = 64)
    private String category;

    @Column(name = "Title", nullable = false, length = 128)
    private String title;

    @Column(name = "Description", nullable = false, length = 1000)
    private String description;

    @Column(name = "ServiceAddress", length = 256)
    private String serviceAddress;

    @Column(name = "PointsReward", nullable = false)
    private Integer pointsReward;

    @Enumerated(EnumType.STRING)
    @Column(name = "Status", nullable = false, length = 32)
    private MutualAidTaskStatus status;

    @Column(name = "ProofUrl", length = 512)
    private String proofUrl;

    @Column(name = "CreatedAt", nullable = false)
    private Instant createdAt;

    @Column(name = "AcceptedAt")
    private Instant acceptedAt;

    @Column(name = "CompletedAt")
    private Instant completedAt;

    @Column(name = "ConfirmedAt")
    private Instant confirmedAt;

    @PrePersist
    void initializeDefaults() {
        if (status == null) {
            status = MutualAidTaskStatus.PUBLISHED;
        }
        if (pointsReward == null) {
            pointsReward = 0;
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
