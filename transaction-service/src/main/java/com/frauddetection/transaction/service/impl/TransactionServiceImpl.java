package com.frauddetection.transaction.service.impl;

import com.frauddetection.transaction.dto.CreateTransactionRequest;
import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.entity.FraudStatus;
import com.frauddetection.transaction.entity.Transaction;
import com.frauddetection.transaction.exception.TransactionNotFoundException;
import com.frauddetection.transaction.kafka.TransactionEventProducer;
import com.frauddetection.transaction.repository.TransactionRepository;
import com.frauddetection.transaction.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionEventProducer transactionEventProducer;

    @Override
    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        Transaction transaction = new Transaction();
        transaction.setAccountId(request.accountId());
        transaction.setAmount(request.amount());
        transaction.setCurrency(request.currency());
        transaction.setTransactionTime(request.transactionTime());

        Transaction savedTransaction = transactionRepository.save(transaction);

        TransactionResponse response = new TransactionResponse(
                savedTransaction.getId(),
                savedTransaction.getAccountId(),
                savedTransaction.getAmount(),
                savedTransaction.getCurrency(),
                savedTransaction.getTransactionTime(),
                savedTransaction.getFraudStatus(),
                savedTransaction.getFraudReason()
        );

        transactionEventProducer.publish(response);

        return response;
    }

    @Override
    public TransactionResponse getTransactionById(UUID id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found"));

        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccountId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getTransactionTime(),
                transaction.getFraudStatus(),
                transaction.getFraudReason()
        );
    }

    @Override
    public Page<TransactionResponse> getTransactions(Pageable pageable) {
        return transactionRepository.findAll(pageable)
                .map(transaction -> new TransactionResponse(
                        transaction.getId(),
                        transaction.getAccountId(),
                        transaction.getAmount(),
                        transaction.getCurrency(),
                        transaction.getTransactionTime(),
                        transaction.getFraudStatus(),
                        transaction.getFraudReason()
                ));
    }

    @Override
    public Page<TransactionResponse> getTransactionsByAccountId(String accountId, Pageable pageable) {
        return transactionRepository.findByAccountId(accountId, pageable)
                .map(transaction -> new TransactionResponse(
                        transaction.getId(),
                        transaction.getAccountId(),
                        transaction.getAmount(),
                        transaction.getCurrency(),
                        transaction.getTransactionTime(),
                        transaction.getFraudStatus(),
                        transaction.getFraudReason()
                ));
    }

    @Override
    public Page<TransactionResponse> getTransactionsByDateRange(Instant startTime, Instant endTime, Pageable pageable) {
        return transactionRepository.findByTransactionTimeBetween(startTime, endTime, pageable)
                .map(transaction ->  new TransactionResponse(
                        transaction.getId(),
                        transaction.getAccountId(),
                        transaction.getAmount(),
                        transaction.getCurrency(),
                        transaction.getTransactionTime(),
                        transaction.getFraudStatus(),
                        transaction.getFraudReason()
                ));
    }

    @Override
    public Page<TransactionResponse> getTransactionsByAccountAndDateRange(String accountId, Instant startTime, Instant endTime, Pageable pageable) {
        return transactionRepository.findByAccountIdAndTransactionTimeBetween(
                accountId,
                startTime,
                endTime,
                pageable
        ).map(transaction -> new TransactionResponse(
                transaction.getId(),
                transaction.getAccountId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getTransactionTime(),
                transaction.getFraudStatus(),
                transaction.getFraudReason()
        ));
    }

    @Override
    public Page<TransactionResponse> getTransactionByFraudStatus(FraudStatus fraudStatus, Pageable pageable) {
        return transactionRepository.findByFraudStatus(fraudStatus, pageable)
                .map(transaction -> new TransactionResponse(
                        transaction.getId(),
                        transaction.getAccountId(),
                        transaction.getAmount(),
                        transaction.getCurrency(),
                        transaction.getTransactionTime(),
                        transaction.getFraudStatus(),
                        transaction.getFraudReason()
                ));
    }
}
