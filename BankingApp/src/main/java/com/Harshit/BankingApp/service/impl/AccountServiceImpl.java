package com.Harshit.BankingApp.service.impl;

import com.Harshit.BankingApp.entity.Account;
import com.Harshit.BankingApp.helper.AccountHelper;
import com.Harshit.BankingApp.repository.AccountRepository;
import com.Harshit.BankingApp.repository.TransferHistoryRepository;
import com.Harshit.BankingApp.entity.TransferHistory;
import com.Harshit.BankingApp.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TransferHistoryRepository transferHistoryRepository;
    private final AccountHelper accountHelper;

    public AccountServiceImpl(AccountRepository accountRepository,
                              TransferHistoryRepository transferHistoryRepository,
                              AccountHelper accountHelper) {
        this.accountRepository = accountRepository;
        this.transferHistoryRepository = transferHistoryRepository;
        this.accountHelper = accountHelper;
    }

    // Create a new account and let the database generate its ID.
    @Override
    public Account createAccount(Account account) {
        account.setId(null);
        return accountRepository.save(account);
    }

    // Find one account using its ID.
    @Override
    public Account getAccountById(Long id) {
        return accountHelper.findAccount(id);
    }

    // Get every account from the database.
    @Override
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // Add money to an account while locking it against other balance changes.
    @Override
    @Transactional
    public Account depositById(Long id, BigDecimal amount) {
        accountHelper.checkPositiveAmount(amount);

        Account account = accountHelper.lockAccount(id);
        account.setBalance(account.getBalance().add(amount));
        return accountRepository.save(account);
    }

    // Remove money if the account has enough funds.
    @Override
    @Transactional
    public Account withdrawById(Long id, BigDecimal amount) {
        accountHelper.checkPositiveAmount(amount);

        Account account = accountHelper.lockAccount(id);
        BigDecimal newBalance = account.getBalance().subtract(amount);
        if (newBalance.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient funds");
        }

        account.setBalance(newBalance);
        return accountRepository.save(account);
    }

    // Move money between two accounts as one locked database transaction.
    @Override
    @Transactional
    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        accountHelper.checkPositiveAmount(amount);
        accountHelper.checkAccountIds(fromAccountId, toAccountId);

        // Lock the lower ID first so simultaneous transfers use the same order.
        Account fromAccount;
        Account toAccount;
        if (fromAccountId < toAccountId) {
            fromAccount = accountHelper.lockAccount(fromAccountId);
            toAccount = accountHelper.lockAccount(toAccountId);
        } else {
            toAccount = accountHelper.lockAccount(toAccountId);
            fromAccount = accountHelper.lockAccount(fromAccountId);
        }

        BigDecimal newSenderBalance = fromAccount.getBalance().subtract(amount);
        if (newSenderBalance.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient funds");
        }

        fromAccount.setBalance(newSenderBalance);
        toAccount.setBalance(toAccount.getBalance().add(amount));
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        TransferHistory history = new TransferHistory();
        history.setFromAccountId(fromAccountId);
        history.setToAccountId(toAccountId);
        history.setAmount(amount);
        history.setCreatedAt(Instant.now());
        transferHistoryRepository.save(history);
    }

    // Delete an account after checking that it exists.
    @Override
    public Account deleteById(Long id) {
        Account account = accountHelper.findAccount(id);
        accountRepository.delete(account);
        return account;
    }
}
