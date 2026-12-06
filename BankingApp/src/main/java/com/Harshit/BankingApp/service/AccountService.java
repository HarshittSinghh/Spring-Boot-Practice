package com.Harshit.BankingApp.service;

import com.Harshit.BankingApp.entity.Account;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {

    Account createAccount(Account account);

    Account getAccountById(Long id);

    List<Account> getAllAccounts();

    Account depositById(Long id, BigDecimal amount);

    Account withdrawById(Long id, BigDecimal amount);

    void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount);

    Account deleteById(Long id);
}
