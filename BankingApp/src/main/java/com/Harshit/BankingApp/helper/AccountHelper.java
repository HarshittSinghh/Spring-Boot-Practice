package com.Harshit.BankingApp.helper;

import com.Harshit.BankingApp.entity.Account;
import com.Harshit.BankingApp.repository.AccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Component
public class AccountHelper {

    private final AccountRepository accountRepository;

    public AccountHelper(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    // Find an account without locking it, for normal reads.
    public Account findAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> accountNotFound(id));
    }

    // Find and lock an account while a balance is being changed.
    public Account lockAccount(Long id) {
        return accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> accountNotFound(id));
    }

    // Make sure a deposit, withdrawal, or transfer amount is positive.
    public void checkPositiveAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Amount must be greater than zero");
        }
    }

    // Make sure the transfer has two different account IDs.
    public void checkAccountIds(Long fromAccountId, Long toAccountId) {
        if (fromAccountId == null || toAccountId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Both account IDs are required");
        }
        if (fromAccountId.equals(toAccountId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Source and destination accounts must be different");
        }
    }

    private ResponseStatusException accountNotFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Account " + id + " not found");
    }
}
