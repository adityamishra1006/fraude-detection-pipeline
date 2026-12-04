package com.frauddetection.transaction.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        String accountId,
        BigDecimal amount,
        String currency,
        Instant transactionTime
        ) {
}
