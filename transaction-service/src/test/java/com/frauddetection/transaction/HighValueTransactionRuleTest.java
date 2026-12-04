package com.frauddetection.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class HighValueTransactionRuleTest {

    private HighValueTransactionRule rule;

    @BeforeEach
    void setup(){
        rule = new HighValueTransactionRule(new BigDecimal("50000"));
    }

    @Test
    void shouldNotFlagSmallTransaction(){
        BigDecimal amount = new BigDecimal("500");

        assertFalse(rule.isSuspicious(amount));
    }

    @Test
    void shouldNotFlagTransactionAtThreshold(){
        BigDecimal amount = new BigDecimal("50000");

        assertFalse(rule.isSuspicious(amount));
    }

    @Test
    void shouldFlagTransactionAboveThreshold(){
        BigDecimal amount = new BigDecimal("50001");

        assertTrue(rule.isSuspicious(amount));
    }

    @Test
    void shouldRejectNullAmount(){
        assertThrows(
                NullPointerException.class,
                () -> rule.isSuspicious(null)
        );
    }

    @Test
    void shouldRejectNegativeAmount(){
        BigDecimal amount = new BigDecimal("-500");

        assertThrows(
                IllegalArgumentException.class,
                () -> rule.isSuspicious(amount)
        );
    }

    @Test
    void shouldRejectNegativeThreshold(){
        assertThrows(
                IllegalArgumentException.class,
                () -> new HighValueTransactionRule(
                        new BigDecimal("-50000")
                )
        );
    }
}
