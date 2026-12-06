package com.Harshit.BankingApp.repository;

import com.Harshit.BankingApp.entity.TransferHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferHistoryRepository extends JpaRepository<TransferHistory, Long> {

}
