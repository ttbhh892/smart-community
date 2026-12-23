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
@Table(name = "AgentExecutionLog", schema = "smart_community")
public class AgentExecutionLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ExecutionID", nullable = false)
    private Long id;

    @Column(name = "UserID", nullable = false)
    private Long userID;

    @Column(name = "TopicID")
    private Long topicID;

    @Column(name = "Intent", nullable = false, length = 64)
    private String intent;

    @Column(name = "Tools", length = 512)
    private String tools;

    @Column(name = "KnowledgeHits", nullable = false)
    private Integer knowledgeHits;

    @Column(name = "ModelProvider", nullable = false, length = 64)
    private String modelProvider;

    @Column(name = "FallbackUsed", nullable = false)
    private Boolean fallbackUsed;

    @Column(name = "ConfirmationRequired", nullable = false)
    private Boolean confirmationRequired;

    @Column(name = "LatencyMs", nullable = false)
    private Long latencyMs;

    @Column(name = "Success", nullable = false)
    private Boolean success;

    @Column(name = "ErrorSummary", length = 512)
    private String errorSummary;

    @Column(name = "CreatedAt", nullable = false)
    private Instant createdAt;

    @PrePersist
    void initializeDefaults() {
        if (knowledgeHits == null) knowledgeHits = 0;
        if (fallbackUsed == null) fallbackUsed = false;
        if (confirmationRequired == null) confirmationRequired = false;
        if (success == null) success = true;
        if (createdAt == null) createdAt = Instant.now();
    }
}
