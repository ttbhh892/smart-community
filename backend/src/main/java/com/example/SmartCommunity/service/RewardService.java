package com.example.SmartCommunity.service;

import com.example.SmartCommunity.dto.RewardItemRequest;
import com.example.SmartCommunity.dto.RewardRedemptionRequest;
import com.example.SmartCommunity.model.RewardItem;
import com.example.SmartCommunity.model.RewardRedemption;
import com.example.SmartCommunity.model.RewardRedemptionStatus;
import com.example.SmartCommunity.repository.RewardItemRepository;
import com.example.SmartCommunity.repository.RewardRedemptionRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class RewardService {

    private final RewardItemRepository rewardItemRepository;
    private final RewardRedemptionRepository redemptionRepository;
    private final PointsService pointsService;
    private final NotificationMessageService notificationService;
    private final OperationAuditLogService auditLogService;

    public RewardService(
            RewardItemRepository rewardItemRepository,
            RewardRedemptionRepository redemptionRepository,
            PointsService pointsService,
            NotificationMessageService notificationService,
            OperationAuditLogService auditLogService) {
        this.rewardItemRepository = rewardItemRepository;
        this.redemptionRepository = redemptionRepository;
        this.pointsService = pointsService;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    public RewardItem createReward(RewardItemRequest request) {
        RewardItem item = new RewardItem();
        item.setRewardName(request.getRewardName().trim());
        item.setDescription(request.getDescription());
        item.setPointsPrice(request.getPointsPrice());
        item.setStock(request.getStock());
        item.setEnabled(request.getEnabled() == null || request.getEnabled());
        item.setCreatedAt(Instant.now());
        RewardItem saved = rewardItemRepository.save(item);
        auditLogService.record(null, "CREATE", "REWARD_ITEM", saved.getId(), null, "CREATED", saved.getRewardName());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<RewardItem> listRewards(Boolean onlyEnabled) {
        if (Boolean.TRUE.equals(onlyEnabled)) {
            return rewardItemRepository.findAllByEnabledTrueOrderByCreatedAtDesc();
        }
        return rewardItemRepository.findAllByOrderByCreatedAtDesc();
    }

    public RewardRedemption redeem(Long rewardID, RewardRedemptionRequest request) {
        if (request.getUserID() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "兑换用户编号不能为空");
        }
        RewardItem item = rewardItemRepository.findByIdForUpdate(rewardID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "权益不存在"));
        RewardRedemption existing = redemptionRepository
                .findByUserIDAndRequestID(request.getUserID(), request.getRequestID())
                .orElse(null);
        if (existing != null) {
            if (!existing.getRewardID().equals(rewardID)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "该兑换请求号已用于其他权益");
            }
            return existing;
        }
        if (!Boolean.TRUE.equals(item.getEnabled())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "该权益已下架");
        }
        if (item.getStock() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "权益库存不足");
        }

        RewardRedemption redemption = new RewardRedemption();
        redemption.setUserID(request.getUserID());
        redemption.setRewardID(item.getId());
        redemption.setRequestID(request.getRequestID());
        redemption.setPointsSpent(item.getPointsPrice());
        redemption.setStatus(RewardRedemptionStatus.REDEEMED);
        redemption.setVerificationCode(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        redemption.setCreatedAt(Instant.now());
        RewardRedemption saved = redemptionRepository.save(redemption);

        pointsService.spend(
                request.getUserID(),
                item.getPointsPrice(),
                "REWARD_REDEMPTION",
                saved.getId(),
                "兑换权益：" + item.getRewardName());

        item.setStock(item.getStock() - 1);
        rewardItemRepository.save(item);
        notificationService.notify(
                request.getUserID(),
                "REWARD_REDEEMED",
                "权益兑换成功",
                "你已成功兑换“" + item.getRewardName() + "”，核销码：" + saved.getVerificationCode(),
                "REWARD_REDEMPTION",
                saved.getId());
        auditLogService.record(
                request.getUserID(),
                "REDEEM",
                "REWARD_ITEM",
                item.getId(),
                "STOCK+" + (item.getStock() + 1),
                "STOCK+" + item.getStock(),
                "兑换码：" + saved.getVerificationCode());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<RewardRedemption> listRedemptions(Long userID) {
        if (userID != null) {
            return redemptionRepository.findAllByUserIDOrderByCreatedAtDesc(userID);
        }
        return redemptionRepository.findAllByOrderByCreatedAtDesc();
    }
}
