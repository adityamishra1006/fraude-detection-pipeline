package com.frauddetection.transaction.service;

import com.frauddetection.transaction.entity.Transaction;

public interface TransactionService {
    Transaction createTransaction(Transaction transaction);
}
