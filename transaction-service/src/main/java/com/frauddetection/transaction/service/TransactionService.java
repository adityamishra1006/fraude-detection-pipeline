package com.frauddetection.transaction.service;


import com.frauddetection.transaction.dto.CreateTransactionRequest;
import com.frauddetection.transaction.dto.TransactionResponse;

import java.util.UUID;

public interface TransactionService {
    TransactionResponse createTransaction(CreateTransactionRequest request);
    TransactionResponse getTransactionById(UUID id);
}
