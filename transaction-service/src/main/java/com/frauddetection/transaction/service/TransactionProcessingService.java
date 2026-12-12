package com.frauddetection.transaction.service;

import com.frauddetection.transaction.dto.TransactionResponse;

public interface TransactionProcessingService {
    void process(TransactionResponse event);
}
