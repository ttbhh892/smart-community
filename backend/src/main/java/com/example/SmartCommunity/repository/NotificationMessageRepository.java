package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.NotificationMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationMessageRepository extends JpaRepository<NotificationMessage, Long> {

    List<NotificationMessage> findAllByReceiverIDOrderByCreatedAtDesc(Long receiverID);

    long countByReceiverIDAndReadFlagFalse(Long receiverID);
}
