package com.frauddetection.transaction.controller;

import com.frauddetection.transaction.dto.CreateTransactionRequest;
import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.entity.FraudStatus;
import com.frauddetection.transaction.exception.TransactionNotFoundException;
import com.frauddetection.transaction.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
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
                request.transactionTime(),
                FraudStatus.PENDING,
                null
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
                Instant.parse("2026-12-05T10:00:00Z"),
                FraudStatus.PENDING,
                null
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

    @Test
    void shouldReturnPaginatedTransactions() {
        TransactionService transactionService = mock(TransactionService.class);
        TransactionController controller = new TransactionController(transactionService);

        Pageable pageable = PageRequest.of(0, 10);
        Page<TransactionResponse> expectedPage = new PageImpl<>(List.of());

        when(transactionService.getTransactions(pageable)).thenReturn(expectedPage);

        var response = controller.getTransactions(pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expectedPage, response.getBody());
        verify(transactionService).getTransactions(pageable);
    }

    @Test
    void shouldReturnPaginatedTransactionsForAccountId() {
        TransactionService transactionService = mock(TransactionService.class);
        TransactionController controller = new TransactionController(transactionService);

        String accountId = "acc-1001";
        Pageable pageable = PageRequest.of(0, 10);
        Page<TransactionResponse> expectedPage = new PageImpl<>(List.of());

        when(transactionService.getTransactionsByAccountId(accountId, pageable))
                .thenReturn(expectedPage);

        var response = controller.getTransactionsByAccountId(accountId, pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expectedPage, response.getBody());
        verify(transactionService).getTransactionsByAccountId(accountId, pageable);
    }

    @Test
    void shouldReturnPaginatedTransactionsForDateRange() {
        TransactionService transactionService = mock(TransactionService.class);
        TransactionController controller = new TransactionController(transactionService);

        Instant startTime = Instant.parse("2026-12-01T00:00:00Z");
        Instant endTime = Instant.parse("2026-12-05T23:59:59Z");
        Pageable pageable = PageRequest.of(0, 10);
        Page<TransactionResponse> expectedPage = new PageImpl<>(List.of());

        when(transactionService.getTransactionsByDateRange(startTime, endTime, pageable))
                .thenReturn(expectedPage);

        var response = controller.getTransactionByDateRange(startTime, endTime, pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expectedPage, response.getBody());
        verify(transactionService).getTransactionsByDateRange(startTime, endTime, pageable);
    }

    @Test
    void shouldReturnPaginatedTransactionsForAccountIdAndDateRange() {
        TransactionService transactionService = mock(TransactionService.class);
        TransactionController controller = new TransactionController(transactionService);

        String accountId = "acc-1001";
        Instant startTime = Instant.parse("2026-12-01T00:00:00Z");
        Instant endTime = Instant.parse("2026-12-05T23:59:59Z");
        Pageable pageable = PageRequest.of(0, 10);
        Page<TransactionResponse> expectedPage = new PageImpl<>(List.of());

        when(transactionService.getTransactionsByAccountAndDateRange(
                accountId, startTime, endTime, pageable
        )).thenReturn(expectedPage);

        var response = controller.getTransactionsByAccountIdAndDateRange(
                accountId, startTime, endTime, pageable
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expectedPage, response.getBody());

        verify(transactionService).getTransactionsByAccountAndDateRange(
                accountId, startTime, endTime, pageable
        );
    }
}
