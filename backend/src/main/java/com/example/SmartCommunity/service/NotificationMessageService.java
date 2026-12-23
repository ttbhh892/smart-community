package com.example.SmartCommunity.service;

import com.example.SmartCommunity.model.NotificationMessage;
import com.example.SmartCommunity.repository.NotificationMessageRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class NotificationMessageService {

    private final NotificationMessageRepository repository;

    public NotificationMessageService(NotificationMessageRepository repository) {
        this.repository = repository;
    }

    public NotificationMessage notify(
            Long receiverID,
            String messageType,
            String title,
            String content,
            String bizType,
            Long bizID) {
        if (receiverID == null) {
            return null;
        }
        NotificationMessage message = new NotificationMessage();
        message.setReceiverID(receiverID);
        message.setMessageType(messageType);
        message.setTitle(title);
        message.setContent(content);
        message.setBizType(bizType);
        message.setBizID(bizID);
        message.setReadFlag(false);
        message.setCreatedAt(Instant.now());
        return repository.save(message);
    }

    @Transactional(readOnly = true)
    public List<NotificationMessage> list(Long receiverID) {
        if (receiverID == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "接收人不能为空");
        }
        return repository.findAllByReceiverIDOrderByCreatedAtDesc(receiverID);
    }

    @Transactional(readOnly = true)
    public long unreadCount(Long receiverID) {
        if (receiverID == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "接收人不能为空");
        }
        return repository.countByReceiverIDAndReadFlagFalse(receiverID);
    }

    public NotificationMessage markRead(Long id, Long operatorID) {
        return markRead(id, operatorID, null);
    }

    public NotificationMessage markRead(
            Long id,
            Long operatorID,
            FamilyDelegationService delegationService) {
        NotificationMessage message = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "消息不存在"));
        if (operatorID == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只能标记自己的消息");
        }
        if (!operatorID.equals(message.getReceiverID())) {
            if (delegationService == null) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只能标记自己的消息");
            }
            delegationService.ensureSelfOrDelegated(message.getReceiverID(), operatorID, "NOTIFICATION");
        }
        message.setReadFlag(true);
        message.setReadAt(Instant.now());
        return repository.save(message);
    }
}
