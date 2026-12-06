package com.Harshit.BankingApp.controller;

import com.Harshit.BankingApp.entity.TransferHistory;
import com.Harshit.BankingApp.service.HistoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/history")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TransferHistory viewTransactionHistoryById(@PathVariable Long id){
        return historyService.findTransactionById(id);
    }

    @GetMapping("/viewAll")
    @ResponseStatus(HttpStatus.OK)
    public List<TransferHistory> viewAllTransaction(){
        return historyService.findAllTransaction();
    }
}
