package com.Harshit.BankingApp.service;

import com.Harshit.BankingApp.entity.Account;
import com.Harshit.BankingApp.repository.AccountRepository;
import com.Harshit.BankingApp.repository.TransferHistoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class AccountDatabaseSafetyTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransferHistoryRepository transferHistoryRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void deposit_waitsUntilAnotherTransactionReleasesTheAccountLock() throws Exception {
        Account account = createAccount("100.00");
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch lockAcquired = new CountDownLatch(1);
        CountDownLatch releaseLock = new CountDownLatch(1);
        CountDownLatch depositStarted = new CountDownLatch(1);

        Future<?> lockHolder = executor.submit(() -> new TransactionTemplate(transactionManager).execute(status -> {
            accountRepository.findByIdForUpdate(account.getId()).orElseThrow();
            lockAcquired.countDown();
            waitForLatch(releaseLock);
            return null;
        }));

        try {
            assertTrue(lockAcquired.await(5, TimeUnit.SECONDS), "The test should acquire the account lock");

            Future<?> deposit = executor.submit(() -> {
                depositStarted.countDown();
                accountService.depositById(account.getId(), new BigDecimal("10.00"));
            });

            assertTrue(depositStarted.await(5, TimeUnit.SECONDS), "The deposit request should start");
            assertThrows(TimeoutException.class,
                    () -> deposit.get(300, TimeUnit.MILLISECONDS),
                    "The deposit should wait while the account row is locked");

            releaseLock.countDown();
            deposit.get(5, TimeUnit.SECONDS);
            lockHolder.get(5, TimeUnit.SECONDS);

            Account updatedAccount = accountRepository.findById(account.getId()).orElseThrow();
            assertEquals(new BigDecimal("110.00"), updatedAccount.getBalance());
        } finally {
            releaseLock.countDown();
            executor.shutdownNow();
            accountRepository.deleteById(account.getId());
        }
    }

    @Test
    void transfer_rollsBackBothBalancesAndHistoryWhenDatabaseRejectsTheUpdate() {
        Account sender = createAccount("10.00");
        Account receiver = createAccount("99999999999999999.99");

        try {
            // This makes the receiver balance exceed the database column's maximum when 1.00 is added.
            assertThrows(RuntimeException.class,
                    () -> accountService.transfer(sender.getId(), receiver.getId(), new BigDecimal("1.00")));

            Account unchangedSender = accountRepository.findById(sender.getId()).orElseThrow();
            Account unchangedReceiver = accountRepository.findById(receiver.getId()).orElseThrow();

            assertEquals(new BigDecimal("10.00"), unchangedSender.getBalance());
            assertEquals(new BigDecimal("99999999999999999.99"), unchangedReceiver.getBalance());
            assertFalse(transferHistoryRepository.findAll().stream()
                    .anyMatch(history -> history.getFromAccountId().equals(sender.getId())
                            && history.getToAccountId().equals(receiver.getId())));
        } finally {
            accountRepository.deleteById(sender.getId());
            accountRepository.deleteById(receiver.getId());
        }
    }

    private Account createAccount(String balance) {
        Account account = new Account(null, "Database safety test", new BigDecimal(balance));
        return accountRepository.saveAndFlush(account);
    }

    private void waitForLatch(CountDownLatch latch) {
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting to release the account lock");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Lock test was interrupted", exception);
        }
    }
}
