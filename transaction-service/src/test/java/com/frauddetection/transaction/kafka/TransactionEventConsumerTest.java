
package com.frauddetection.transaction.kafka;

import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.entity.FraudStatus;
import com.frauddetection.transaction.service.TransactionProcessingService;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class TransactionEventConsumerTest {

    private final ObjectMapper objectMapper =
            mock(ObjectMapper.class);

    private final TransactionProcessingService transactionProcessingService =
            mock(TransactionProcessingService.class);

    private final TransactionEventConsumer consumer =
            new TransactionEventConsumer(
                    objectMapper,
                    transactionProcessingService
            );

    @Test
    void shouldDeserializeMessageAndProcessTransaction() throws Exception {

        UUID transactionId = UUID.randomUUID();

        TransactionResponse event = new TransactionResponse(
                transactionId,
                "acc-1001",
                new BigDecimal("150000"),
                "INR",
                Instant.now(),
                FraudStatus.PENDING,
                null
        );

        when(objectMapper.readValue(
                "test-message",
                TransactionResponse.class
        )).thenReturn(event);

        consumer.consume("test-message");

        verify(transactionProcessingService).process(event);
    }

    @Test
    void shouldThrowExceptionWhenMessageDeserializationFails()
            throws Exception {

        when(objectMapper.readValue(
                "invalid-message",
                TransactionResponse.class
        )).thenThrow(mock(JacksonException.class));

        assertThrows(
                JacksonException.class,
                () -> consumer.consume("invalid-message")
        );

        verifyNoInteractions(transactionProcessingService);
    }

    @Test
    void shouldPropagateExceptionWhenTransactionProcessingFails()
            throws Exception {

        UUID transactionId = UUID.randomUUID();

        TransactionResponse event = new TransactionResponse(
                transactionId,
                "acc-1001",
                new BigDecimal("150000"),
                "INR",
                Instant.now(),
                FraudStatus.PENDING,
                null
        );

        when(objectMapper.readValue(
                "test-message",
                TransactionResponse.class
        )).thenReturn(event);

        doThrow(new IllegalStateException("Database processing failed"))
                .when(transactionProcessingService)
                .process(event);

        assertThrows(
                IllegalStateException.class,
                () -> consumer.consume("test-message")
        );
    }

    @Test
    void shouldPassCorrectEventToProcessingService() throws Exception {

        UUID transactionId = UUID.randomUUID();

        TransactionResponse event = new TransactionResponse(
                transactionId,
                "acc-1002",
                new BigDecimal("2500"),
                "INR",
                Instant.now(),
                FraudStatus.PENDING,
                null
        );

        when(objectMapper.readValue(
                "another-message",
                TransactionResponse.class
        )).thenReturn(event);

        consumer.consume("another-message");

        ArgumentCaptor<TransactionResponse> captor =
                ArgumentCaptor.forClass(TransactionResponse.class);

        verify(transactionProcessingService).process(captor.capture());

        org.junit.jupiter.api.Assertions.assertEquals(
                event,
                captor.getValue()
        );
    }
}
