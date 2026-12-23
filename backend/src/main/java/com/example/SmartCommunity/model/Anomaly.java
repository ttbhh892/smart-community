package com.example.SmartCommunity.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "anomalies")
public class Anomaly {

    @Id
    @Column(name = "event_id", nullable = false, length = 32)
    private String eventId;

    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    @Column(name = "process_status", nullable = false)
    private Integer processStatus;

    @Column(name = "event_timestamp", nullable = false)
    private String eventTimestamp;

    @Lob
    @Column(name = "image_data", columnDefinition = "LONGBLOB")
    private byte[] imageData;

    @Column(name = "event_analysis", columnDefinition = "TEXT")
    private String eventAnalysis;

    @Column(name = "event_background", columnDefinition = "TEXT")
    private String eventBackground;
}