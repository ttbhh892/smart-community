package com.example.SmartCommunity.service;

import com.example.SmartCommunity.model.PointsAccount;
import com.example.SmartCommunity.model.PointsLedger;
import com.example.SmartCommunity.model.PointsLedgerType;
import com.example.SmartCommunity.repository.PointsAccountRepository;
import com.example.SmartCommunity.repository.PointsLedgerRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class PointsService {

    private final PointsAccountRepository accountRepository;
    private final PointsLedgerRepository ledgerRepository;

    public PointsService(
            PointsAccountRepository accountRepository,
            PointsLedgerRepository ledgerRepository) {
        this.accountRepository = accountRepository;
        this.ledgerRepository = ledgerRepository;
    }

    public PointsAccount getOrCreateAccount(Long userID) {
        return accountRepository.findByUserID(userID).orElseGet(() -> {
            PointsAccount account = new PointsAccount();
            account.setUserID(userID);
            account.setAvailablePoints(0);
            account.setCreatedAt(Instant.now());
            account.setUpdatedAt(Instant.now());
            return accountRepository.save(account);
        });
    }

    @Transactional(readOnly = true)
    public List<PointsLedger> listLedger(Long userID) {
        return ledgerRepository.findAllByUserIDOrderByCreatedAtDesc(userID);
    }

    public PointsLedger earnOnce(Long userID, Integer amount, String bizType, Long bizID, String remark) {
        validateUserAndBiz(userID, bizType, bizID);
        PointsAccount account = getOrCreateAccountForUpdate(userID);
        PointsLedger existing = ledgerRepository.findByUserIDAndBizTypeAndBizID(userID, bizType, bizID).orElse(null);
        if (existing != null) {
            return existing;
        }
        return changePoints(account, amount, PointsLedgerType.EARN, bizType, bizID, remark);
    }

    public PointsLedger spend(Long userID, Integer amount, String bizType, Long bizID, String remark) {
        validateUserAndBiz(userID, bizType, bizID);
        PointsAccount account = getOrCreateAccountForUpdate(userID);
        return changePoints(account, -amount, PointsLedgerType.SPEND, bizType, bizID, remark);
    }

    private PointsLedger changePoints(
            PointsAccount account,
            Integer changeAmount,
            PointsLedgerType ledgerType,
            String bizType,
            Long bizID,
            String remark) {
        if (changeAmount == null || changeAmount == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "积分变动数量不能为 0");
        }
        validateUserAndBiz(account.getUserID(), bizType, bizID);
        int nextBalance = account.getAvailablePoints() + changeAmount;
        if (nextBalance < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "积分余额不足");
        }
        account.setAvailablePoints(nextBalance);
        account.setUpdatedAt(Instant.now());
        accountRepository.save(account);

        PointsLedger ledger = new PointsLedger();
        ledger.setUserID(account.getUserID());
        ledger.setLedgerType(ledgerType);
        ledger.setChangeAmount(changeAmount);
        ledger.setBalanceAfter(nextBalance);
        ledger.setBizType(bizType);
        ledger.setBizID(bizID);
        ledger.setRemark(remark);
        ledger.setCreatedAt(Instant.now());
        return ledgerRepository.save(ledger);
    }

    private PointsAccount getOrCreateAccountForUpdate(Long userID) {
        accountRepository.ensureAccountExists(userID);
        return accountRepository.findByUserIDForUpdate(userID)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "积分账户初始化失败"));
    }

    private void validateUserAndBiz(Long userID, String bizType, Long bizID) {
        if (userID == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户编号不能为空");
        }
        if (bizType == null || bizType.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "积分业务类型不能为空");
        }
        if (bizID == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "积分业务编号不能为空");
        }
    }
}
