package com.frauddetection.transaction;

import java.math.BigDecimal;
import java.util.Objects;

public class HighValueTransactionRule {
    public final BigDecimal threshold;

    public HighValueTransactionRule(BigDecimal threshold){
        Objects.requireNonNull(threshold, "Threshold cannot be null.");

        if(threshold.signum() < 0){
            throw new IllegalArgumentException("Threshold cannot be negative.");
        }

        this.threshold = threshold;
    }

    public boolean isSuspicious(BigDecimal amount){
        Objects.requireNonNull(amount, "Amount cannot be null.");

        if(amount.signum() < 0){
            throw new IllegalArgumentException("Amount cannot be negative.");
        }

        return amount.compareTo(threshold) > 0;
    }

}
