package com.frauddetection.transaction.service;


import com.frauddetection.transaction.dto.CreateTransactionRequest;
import com.frauddetection.transaction.dto.TransactionResponse;

public interface TransactionService {
    TransactionResponse createTransaction(CreateTransactionRequest request);
}
