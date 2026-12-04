package com.frauddetection.transaction.service.impl;

import com.frauddetection.transaction.dto.CreateTransactionRequest;
import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.entity.Transaction;
import com.frauddetection.transaction.repository.TransactionRepository;
import com.frauddetection.transaction.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;

    @Override
    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        Transaction transaction = new Transaction();
        transaction.setAccountId(request.accountId());
        transaction.setAmount(request.amount());
        transaction.setCurrency(request.currency());
        transaction.setTransactionTime(request.transactionTime());

        Transaction savedTransaction = transactionRepository.save(transaction);

        return new TransactionResponse(
                savedTransaction.getId(),
                savedTransaction.getAccountId(),
                savedTransaction.getAmount(),
                savedTransaction.getCurrency(),
                savedTransaction.getTransactionTime()
        );
    }
}
