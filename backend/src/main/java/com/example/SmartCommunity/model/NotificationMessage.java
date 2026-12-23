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
@Table(name = "NotificationMessage", schema = "smart_community")
public class NotificationMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MessageID", nullable = false)
    private Long id;

    @Column(name = "ReceiverID", nullable = false)
    private Long receiverID;

    @Column(name = "MessageType", nullable = false, length = 64)
    private String messageType;

    @Column(name = "Title", nullable = false, length = 128)
    private String title;

    @Column(name = "Content", nullable = false, length = 1024)
    private String content;

    @Column(name = "BizType", length = 64)
    private String bizType;

    @Column(name = "BizID")
    private Long bizID;

    @Column(name = "ReadFlag", nullable = false)
    private Boolean readFlag;

    @Column(name = "CreatedAt", nullable = false)
    private Instant createdAt;

    @Column(name = "ReadAt")
    private Instant readAt;

    @PrePersist
    void initializeDefaults() {
        if (readFlag == null) {
            readFlag = false;
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
