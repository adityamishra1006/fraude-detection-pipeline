package com.frauddetection.transaction.repository;

import com.frauddetection.transaction.entity.FraudStatus;
import com.frauddetection.transaction.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Page<Transaction> findByAccountId(String accountId, Pageable pageable);
    Page<Transaction> findByTransactionTimeBetween(
            Instant startTime,
            Instant endTime,
            Pageable pageable
    );
    Page<Transaction> findByAccountIdAndTransactionTimeBetween(
            String accountId,
            Instant startTime,
            Instant endTime,
            Pageable pageable
    );

    Page<Transaction> findByFraudStatus(FraudStatus fraudStatus, Pageable pageable);
}
