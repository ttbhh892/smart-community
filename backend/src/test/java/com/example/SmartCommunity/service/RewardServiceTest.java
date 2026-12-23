package com.example.SmartCommunity.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.SmartCommunity.dto.RewardRedemptionRequest;
import com.example.SmartCommunity.model.RewardItem;
import com.example.SmartCommunity.model.RewardRedemption;
import com.example.SmartCommunity.repository.RewardItemRepository;
import com.example.SmartCommunity.repository.RewardRedemptionRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class RewardServiceTest {

    @Mock
    private RewardItemRepository rewardItemRepository;

    @Mock
    private RewardRedemptionRepository redemptionRepository;

    @Mock
    private PointsService pointsService;

    @Mock
    private NotificationMessageService notificationService;

    @Mock
    private OperationAuditLogService auditLogService;

    private RewardService service;

    @BeforeEach
    void setUp() {
        service = new RewardService(
                rewardItemRepository,
                redemptionRepository,
                pointsService,
                notificationService,
                auditLogService);
    }

    @Test
    void repeatedRequestReturnsExistingRedemptionWithoutSpendingAgain() {
        RewardItem item = reward(1L);
        RewardRedemption existing = redemption(1L);
        RewardRedemptionRequest request = request("request-001");
        when(rewardItemRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(item));
        when(redemptionRepository.findByUserIDAndRequestID(10L, "request-001"))
                .thenReturn(Optional.of(existing));

        RewardRedemption result = service.redeem(1L, request);

        assertSame(existing, result);
        verify(pointsService, never()).spend(10L, 100, "REWARD_REDEMPTION", 20L, "兑换权益：测试权益");
        verify(redemptionRepository, never()).save(existing);
    }

    @Test
    void reusedRequestForAnotherRewardIsRejected() {
        RewardRedemption existing = redemption(2L);
        when(rewardItemRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(reward(1L)));
        when(redemptionRepository.findByUserIDAndRequestID(10L, "request-001"))
                .thenReturn(Optional.of(existing));

        assertThrows(ResponseStatusException.class, () -> service.redeem(1L, request("request-001")));
        verify(pointsService, never()).spend(10L, 100, "REWARD_REDEMPTION", 20L, "兑换权益：测试权益");
    }

    private RewardItem reward(Long id) {
        RewardItem item = new RewardItem();
        item.setId(id);
        item.setRewardName("测试权益");
        item.setPointsPrice(100);
        item.setStock(5);
        item.setEnabled(true);
        return item;
    }

    private RewardRedemption redemption(Long rewardID) {
        RewardRedemption redemption = new RewardRedemption();
        redemption.setId(20L);
        redemption.setUserID(10L);
        redemption.setRewardID(rewardID);
        redemption.setRequestID("request-001");
        return redemption;
    }

    private RewardRedemptionRequest request(String requestID) {
        RewardRedemptionRequest request = new RewardRedemptionRequest();
        request.setUserID(10L);
        request.setRequestID(requestID);
        return request;
    }
}
