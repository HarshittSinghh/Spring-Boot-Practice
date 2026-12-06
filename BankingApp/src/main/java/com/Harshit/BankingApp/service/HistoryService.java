package com.Harshit.BankingApp.service;

import com.Harshit.BankingApp.entity.TransferHistory;
import com.Harshit.BankingApp.repository.TransferHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


@Service
public class HistoryService {

    private final TransferHistoryRepository thr;

    public HistoryService(TransferHistoryRepository thr) {
        this.thr = thr;
    }

    public TransferHistory findTransactionById(Long id) {
        return thr.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Transfer history record " + id + " not found"));
    }

    public List<TransferHistory> findAllTransaction() {
        return thr.findAll();

    }
}
