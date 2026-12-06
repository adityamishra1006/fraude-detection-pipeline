package com.frauddetection.transaction.service;


import com.frauddetection.transaction.dto.CreateTransactionRequest;
import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.entity.FraudStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;

public interface TransactionService {
    TransactionResponse createTransaction(CreateTransactionRequest request);
    TransactionResponse getTransactionById(UUID id);
    Page<TransactionResponse> getTransactions(Pageable pageable);
    Page<TransactionResponse> getTransactionsByAccountId(String accountId, Pageable pageable);
    Page<TransactionResponse> getTransactionsByDateRange(Instant startTime, Instant endTime, Pageable pageable);
    Page<TransactionResponse> getTransactionsByAccountAndDateRange(String accountId, Instant startTime, Instant endTime, Pageable pageable);
    Page<TransactionResponse> getTransactionByFraudStatus(FraudStatus fraudStatus, Pageable pageable);
}
