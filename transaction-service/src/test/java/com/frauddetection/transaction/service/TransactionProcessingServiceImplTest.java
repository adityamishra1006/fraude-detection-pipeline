
package com.frauddetection.transaction.service;

import com.frauddetection.transaction.HighValueTransactionRule;
import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.entity.FraudAlert;
import com.frauddetection.transaction.entity.FraudStatus;
import com.frauddetection.transaction.entity.Transaction;
import com.frauddetection.transaction.repository.FraudAlertRepository;
import com.frauddetection.transaction.repository.TransactionRepository;

import com.frauddetection.transaction.service.impl.TransactionProcessingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionProcessingServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private FraudAlertRepository fraudAlertRepository;

    private TransactionProcessingServiceImpl service;

    private Transaction transaction;
    private TransactionResponse event;

    @BeforeEach
    void setUp() {
        BigDecimal threshold = new BigDecimal("50000");

        HighValueTransactionRule rule =
                new HighValueTransactionRule(threshold);

        service = new TransactionProcessingServiceImpl(
                transactionRepository,
                fraudAlertRepository,
                rule,
                threshold
        );

        UUID id = UUID.randomUUID();

        transaction = new Transaction();
        transaction.setId(id);
        transaction.setAmount(new BigDecimal("60000"));
        transaction.setFraudStatus(FraudStatus.PENDING);

        event = new TransactionResponse(
                id,
                "acc-1001",
                new BigDecimal("60000"),
                "INR",
                Instant.now(),
                FraudStatus.PENDING,
                null
        );
    }


    @Test
    void shouldFlagHighValueTransactionAndCreateAlert() {

        when(transactionRepository.findById(event.id()))
                .thenReturn(Optional.of(transaction));

        when(fraudAlertRepository.existsByTransaction_Id(transaction.getId()))
                .thenReturn(false);

        service.process(event);

        assertEquals(
                FraudStatus.FLAGGED,
                transaction.getFraudStatus()
        );

        assertNotNull(transaction.getFraudReason());
        assertNotNull(transaction.getFraudCheckedAt());

        verify(transactionRepository).save(transaction);
        verify(fraudAlertRepository).save(any(FraudAlert.class));
    }

    @Test
    void shouldMarkNormalTransactionAsClear() {

        TransactionResponse normalEvent = new TransactionResponse(
                event.id(),
                "acc-1001",
                new BigDecimal("2000"),
                "INR",
                Instant.now(),
                FraudStatus.PENDING,
                null
        );

        when(transactionRepository.findById(normalEvent.id()))
                .thenReturn(Optional.of(transaction));

        service.process(normalEvent);

        assertEquals(
                FraudStatus.CLEAR,
                transaction.getFraudStatus()
        );

        assertNull(transaction.getFraudReason());

        verify(transactionRepository).save(transaction);

        verify(fraudAlertRepository, never())
                .save(any(FraudAlert.class));
    }

    @Test
    void shouldNotCreateDuplicateFraudAlert() {

        when(transactionRepository.findById(event.id()))
                .thenReturn(Optional.of(transaction));

        when(fraudAlertRepository.existsByTransaction_Id(transaction.getId()))
                .thenReturn(true);

        service.process(event);

        assertEquals(
                FraudStatus.FLAGGED,
                transaction.getFraudStatus()
        );

        verify(transactionRepository).save(transaction);

        verify(fraudAlertRepository, never())
                .save(any(FraudAlert.class));
    }

    @Test
    void shouldThrowExceptionWhenTransactionDoesNotExist() {

        when(transactionRepository.findById(event.id()))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalStateException.class,
                () -> service.process(event)
        );

        verify(transactionRepository, never())
                .save(any(Transaction.class));

        verify(fraudAlertRepository, never())
                .save(any(FraudAlert.class));
    }
}
