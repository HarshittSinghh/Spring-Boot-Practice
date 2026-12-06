package com.Harshit.BankingApp.controller;

import com.Harshit.BankingApp.dto.WithdrawRequest;
import com.Harshit.BankingApp.dto.TransferRequest;
import com.Harshit.BankingApp.entity.Account;
import com.Harshit.BankingApp.dto.DepositRequest;
import com.Harshit.BankingApp.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Get account details by ID, for example: GET /api/accounts/1
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Account getAccountById(@PathVariable Long id){
        return accountService.getAccountById(id);
    }

    // Get all accounts
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    // Add Account REST API
    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public Account createAccount(@RequestBody Account account) {
        return accountService.createAccount(account);
    }

    // Deposit money into an account
    @PutMapping("/{id}/deposit")
    @ResponseStatus(HttpStatus.OK)
    public Account depositToAccount(@PathVariable Long id, @RequestBody DepositRequest request){
        return accountService.depositById(id, request.getAmount());
    }

    // Withdraw money from the account
    @PutMapping("/{id}/withdraw")
    @ResponseStatus(HttpStatus.OK)
    public Account withdrawById(@PathVariable Long id, @RequestBody WithdrawRequest request){
        return accountService.withdrawById(id, request.getAmount());
    }

    // Transfer money between two accounts
    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void transfer(@RequestBody TransferRequest request) {
        accountService.transfer(request.getFromAccountId(), request.getToAccountId(), request.getAmount());
    }

    // Delete Account ById
    @DeleteMapping("/delete/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Account deleteById(@PathVariable Long id){
        return accountService.deleteById(id);
    }
}
