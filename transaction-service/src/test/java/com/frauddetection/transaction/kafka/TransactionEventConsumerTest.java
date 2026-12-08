package com.frauddetection.transaction.kafka;

import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.entity.FraudAlert;
import com.frauddetection.transaction.entity.FraudStatus;
import com.frauddetection.transaction.entity.Transaction;
import com.frauddetection.transaction.repository.FraudAlertRepository;
import com.frauddetection.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransactionEventConsumerTest {

    private final ObjectMapper objectMapper = mock(ObjectMapper.class);
    private final TransactionRepository transactionRepository =
            mock(TransactionRepository.class);
    private final FraudAlertRepository fraudAlertRepository =
            mock(FraudAlertRepository.class);

    private final TransactionEventConsumer consumer =
            new TransactionEventConsumer(
                    objectMapper,
                    transactionRepository,
                    new BigDecimal("100000"),
                    fraudAlertRepository
            );

    @Test
    void shouldCreateAlertWhenTransactionIsFlagged() throws Exception {
        UUID transactionId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("150000");

        TransactionResponse event = new TransactionResponse(
                transactionId,
                "acc-1001",
                amount,
                "INR",
                Instant.now(),
                FraudStatus.PENDING,
                null
        );

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setAccountId("acc-1001");
        transaction.setAmount(amount);
        transaction.setTransactionTime(event.transactionTime());
        transaction.setCurrency("INR");

        when(objectMapper.readValue("test-message", TransactionResponse.class))
                .thenReturn(event);
        when(transactionRepository.findById(transactionId))
                .thenReturn(Optional.of(transaction));
        when(fraudAlertRepository.existsByTransaction_Id(transactionId))
                .thenReturn(false);

        consumer.consume("test-message");

        verify(transactionRepository).save(transaction);
        verify(fraudAlertRepository).save(any(FraudAlert.class));
    }

    @Test
    void shouldNotCreateAlertWhenTransactionIsClear() throws Exception {
        UUID transactionId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("500");

        TransactionResponse event = new TransactionResponse(
                transactionId,
                "acc-1001",
                amount,
                "INR",
                Instant.now(),
                FraudStatus.PENDING,
                null
        );

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setAccountId("acc-1001");
        transaction.setAmount(amount);
        transaction.setTransactionTime(event.transactionTime());
        transaction.setCurrency("INR");

        when(objectMapper.readValue("test-message", TransactionResponse.class))
                .thenReturn(event);
        when(transactionRepository.findById(transactionId))
                .thenReturn(Optional.of(transaction));

        consumer.consume("test-message");

        verify(transactionRepository).save(transaction);
        verify(fraudAlertRepository, never()).save(any(FraudAlert.class));
    }

    @Test
    void shouldNotCreateDuplicateAlertWhenAlertAlreadyExists() throws Exception {
        UUID transactionId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("150000");

        TransactionResponse event = new TransactionResponse(
                transactionId,
                "acc-1001",
                amount,
                "INR",
                Instant.now(),
                FraudStatus.PENDING,
                null
        );

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setAccountId("acc-1001");
        transaction.setAmount(amount);
        transaction.setTransactionTime(event.transactionTime());
        transaction.setCurrency("INR");

        when(objectMapper.readValue("test-message", TransactionResponse.class))
                .thenReturn(event);
        when(transactionRepository.findById(transactionId))
                .thenReturn(Optional.of(transaction));
        when(fraudAlertRepository.existsByTransaction_Id(transactionId))
                .thenReturn(true);

        consumer.consume("test-message");

        verify(transactionRepository).save(transaction);
        verify(fraudAlertRepository, never()).save(any(FraudAlert.class));
    }
}