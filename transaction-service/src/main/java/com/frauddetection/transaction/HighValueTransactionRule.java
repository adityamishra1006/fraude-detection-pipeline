
package com.frauddetection.transaction;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;

@Component
public class HighValueTransactionRule {

    private final BigDecimal threshold;

    public HighValueTransactionRule(
            @Value("${app.fraud.high-value-threshold}") BigDecimal threshold
    ) {
        Objects.requireNonNull(threshold, "Threshold cannot be null");

        if (threshold.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Threshold cannot be negative"
            );
        }

        this.threshold = threshold;
    }

    public boolean isSuspicious(BigDecimal amount) {

        Objects.requireNonNull(amount, "Transaction amount cannot be null");

        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Transaction amount cannot be negative"
            );
        }

        return amount.compareTo(threshold) > 0;
    }
}