package com.Harshit.BankingApp.service;

import com.Harshit.BankingApp.entity.Account;
import com.Harshit.BankingApp.entity.TransferHistory;
import com.Harshit.BankingApp.helper.AccountHelper;
import com.Harshit.BankingApp.repository.AccountRepository;
import com.Harshit.BankingApp.repository.TransferHistoryRepository;
import com.Harshit.BankingApp.service.impl.AccountServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountServiceImplTest {

    private AccountRepository accountRepository;
    private TransferHistoryRepository transferHistoryRepository;
    private AccountServiceImpl accountService;

    @BeforeEach
    void setUp() {
        accountRepository = mock(AccountRepository.class);
        transferHistoryRepository = mock(TransferHistoryRepository.class);

        AccountHelper accountHelper = new AccountHelper(accountRepository);
        accountService = new AccountServiceImpl(
                accountRepository,
                transferHistoryRepository,
                accountHelper
        );
    }

    @Test
    void transfer_movesMoneyAndSavesHistory() {
        Account sender = account(1L, "500.00");
        Account receiver = account(2L, "100.00");
        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sender));
        when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(receiver));

        accountService.transfer(1L, 2L, new BigDecimal("125.00"));

        assertEquals(new BigDecimal("375.00"), sender.getBalance());
        assertEquals(new BigDecimal("225.00"), receiver.getBalance());
        verify(accountRepository).save(sender);
        verify(accountRepository).save(receiver);
        verify(transferHistoryRepository).save(any(TransferHistory.class));
    }

    @Test
    void transfer_savesHistoryWithTheTransferDetails() {
        Account sender = account(1L, "500.00");
        Account receiver = account(2L, "100.00");
        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sender));
        when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(receiver));

        accountService.transfer(1L, 2L, new BigDecimal("125.00"));

        ArgumentCaptor<TransferHistory> historyCaptor = ArgumentCaptor.forClass(TransferHistory.class);
        verify(transferHistoryRepository).save(historyCaptor.capture());
        TransferHistory history = historyCaptor.getValue();

        assertEquals(1L, history.getFromAccountId());
        assertEquals(2L, history.getToAccountId());
        assertEquals(new BigDecimal("125.00"), history.getAmount());
        assertNotNull(history.getCreatedAt());
    }

    @Test
    void transfer_rejectsZeroAmount() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.transfer(1L, 2L, BigDecimal.ZERO)
        );

        assertEquals(HttpStatus.BAD_REQUEST.value(), exception.getStatusCode().value());
        verify(accountRepository, never()).findByIdForUpdate(any());
        verify(transferHistoryRepository, never()).save(any());
    }

    @Test
    void transfer_rejectsNegativeAmount() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.transfer(1L, 2L, new BigDecimal("-10.00"))
        );

        assertEquals(HttpStatus.BAD_REQUEST.value(), exception.getStatusCode().value());
        verify(accountRepository, never()).findByIdForUpdate(any());
        verify(transferHistoryRepository, never()).save(any());
    }

    @Test
    void transfer_rejectsSameAccount() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.transfer(1L, 1L, new BigDecimal("10.00"))
        );

        assertEquals(HttpStatus.BAD_REQUEST.value(), exception.getStatusCode().value());
        verify(accountRepository, never()).findByIdForUpdate(any());
        verify(transferHistoryRepository, never()).save(any());
    }

    @Test
    void transfer_rejectsInsufficientFundsWithoutSaving() {
        Account sender = account(1L, "50.00");
        Account receiver = account(2L, "100.00");
        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sender));
        when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(receiver));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.transfer(1L, 2L, new BigDecimal("75.00"))
        );

        assertEquals(HttpStatus.BAD_REQUEST.value(), exception.getStatusCode().value());
        assertEquals(new BigDecimal("50.00"), sender.getBalance());
        assertEquals(new BigDecimal("100.00"), receiver.getBalance());
        verify(accountRepository, never()).save(any(Account.class));
        verify(transferHistoryRepository, never()).save(any(TransferHistory.class));
    }

    @Test
    void transfer_returnsNotFoundWhenAnAccountDoesNotExist() {
        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.transfer(1L, 2L, new BigDecimal("10.00"))
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), exception.getStatusCode().value());
        verify(transferHistoryRepository, never()).save(any(TransferHistory.class));
    }

    @Test
    void deposit_addsMoneyToTheAccount() {
        Account account = account(1L, "100.00");
        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(account)).thenReturn(account);

        Account updatedAccount = accountService.depositById(1L, new BigDecimal("25.00"));

        assertEquals(new BigDecimal("125.00"), updatedAccount.getBalance());
    }

    @Test
    void withdraw_rejectsAmountGreaterThanBalance() {
        Account account = account(1L, "40.00");
        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.withdrawById(1L, new BigDecimal("50.00"))
        );

        assertEquals(HttpStatus.BAD_REQUEST.value(), exception.getStatusCode().value());
        assertEquals(new BigDecimal("40.00"), account.getBalance());
        verify(accountRepository, never()).save(any(Account.class));
    }

    private Account account(Long id, String balance) {
        return new Account(id, "Test Account", new BigDecimal(balance));
    }
}
