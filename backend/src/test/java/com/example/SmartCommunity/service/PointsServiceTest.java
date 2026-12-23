package com.example.SmartCommunity.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.SmartCommunity.model.PointsAccount;
import com.example.SmartCommunity.model.PointsLedger;
import com.example.SmartCommunity.repository.PointsAccountRepository;
import com.example.SmartCommunity.repository.PointsLedgerRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PointsServiceTest {

    @Mock
    private PointsAccountRepository accountRepository;
    @Mock
    private PointsLedgerRepository ledgerRepository;

    private PointsService service;

    @BeforeEach
    void setUp() {
        service = new PointsService(accountRepository, ledgerRepository);
    }

    @Test
    void spendLocksAccountAndUpdatesBalanceAtomically() {
        PointsAccount account = account(100);
        when(accountRepository.findByUserIDForUpdate(1L)).thenReturn(Optional.of(account));
        when(ledgerRepository.save(any(PointsLedger.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PointsLedger ledger = service.spend(1L, 30, "REWARD_REDEMPTION", 7L, "兑换权益");

        assertEquals(70, account.getAvailablePoints());
        assertEquals(-30, ledger.getChangeAmount());
        assertEquals(70, ledger.getBalanceAfter());
        verify(accountRepository).ensureAccountExists(1L);
        verify(accountRepository).save(account);
    }

    @Test
    void insufficientBalanceDoesNotWriteLedger() {
        PointsAccount account = account(20);
        when(accountRepository.findByUserIDForUpdate(1L)).thenReturn(Optional.of(account));

        assertThrows(ResponseStatusException.class,
                () -> service.spend(1L, 30, "REWARD_REDEMPTION", 7L, "兑换权益"));

        verify(ledgerRepository, never()).save(any(PointsLedger.class));
    }

    @Test
    void earnOnceReturnsExistingLedgerWithoutChangingBalance() {
        PointsAccount account = account(100);
        PointsLedger existing = new PointsLedger();
        when(accountRepository.findByUserIDForUpdate(1L)).thenReturn(Optional.of(account));
        when(ledgerRepository.findByUserIDAndBizTypeAndBizID(1L, "MUTUAL_AID_TASK", 9L))
                .thenReturn(Optional.of(existing));

        PointsLedger result = service.earnOnce(1L, 30, "MUTUAL_AID_TASK", 9L, "互助奖励");

        assertSame(existing, result);
        assertEquals(100, account.getAvailablePoints());
        verify(accountRepository, never()).save(any(PointsAccount.class));
    }

    private PointsAccount account(int balance) {
        PointsAccount account = new PointsAccount();
        account.setUserID(1L);
        account.setAvailablePoints(balance);
        return account;
    }
}
