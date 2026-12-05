package com.frauddetection.transaction.repository;

import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    TransactionResponse getTransactionsById(UUID id);
}
