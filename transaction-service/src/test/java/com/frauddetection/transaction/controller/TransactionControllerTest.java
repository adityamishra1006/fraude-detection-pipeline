package com.frauddetection.transaction.controller;

import com.frauddetection.transaction.dto.CreateTransactionRequest;
import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.exception.TransactionNotFoundException;
import com.frauddetection.transaction.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class TransactionControllerTest {

    @Test
    void createTransactionReturnsCreatedResponse(){
        TransactionService transactionService = mock(TransactionService.class);
        TransactionController controller = new TransactionController(transactionService);

        CreateTransactionRequest request = new CreateTransactionRequest(
                "acc-1001",
                new BigDecimal("250.00"),
                "INR",
                Instant.parse("2026-12-04T10:00:00Z")
        );

        TransactionResponse expectedResponse = new TransactionResponse(
                UUID.randomUUID(),
                request.accountId(),
                request.amount(),
                request.currency(),
                request.transactionTime()
        );

        when(transactionService.createTransaction(request)).thenReturn(expectedResponse);

        var response = controller.createTransaction(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(expectedResponse, response.getBody());
        verify(transactionService).createTransaction(request);
    }

    @Test
    void shouldReturnTransactionById(){
        TransactionService transactionService = mock(TransactionService.class);
        TransactionController controller = new TransactionController(transactionService);

        UUID transactionId = UUID.randomUUID();

        TransactionResponse expectedResponse = new TransactionResponse(
                transactionId,
                "acc-1001",
                new BigDecimal("250.00"),
                "INR",
                Instant.parse("2026-12-05T10:00:00Z")
        );

        when(transactionService.getTransactionById(transactionId))
                .thenReturn(expectedResponse);

        var response = controller.getTransactionById(transactionId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expectedResponse, response.getBody());
        verify(transactionService).getTransactionById(transactionId);
    }

    @Test
    void shouldPropagateNotFoundExceptionWhenTransactionDoesNotExist() {
        TransactionService transactionService = mock(TransactionService.class);
        TransactionController controller = new TransactionController(transactionService);

        UUID transactionId = UUID.randomUUID();

        when(transactionService.getTransactionById(transactionId))
                .thenThrow(new TransactionNotFoundException("Transaction not found"));

        assertThrows(
                TransactionNotFoundException.class,
                () -> controller.getTransactionById(transactionId)
        );

        verify(transactionService).getTransactionById(transactionId);
    }
}
