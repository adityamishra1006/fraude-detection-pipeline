package com.frauddetection.transaction.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FraudAlertResponse(
        UUID alertId,
        UUID transactionId,
        String accountId,
        BigDecimal amount,
        String currency,
        String reason,
        Instant createdAt
) {
}
