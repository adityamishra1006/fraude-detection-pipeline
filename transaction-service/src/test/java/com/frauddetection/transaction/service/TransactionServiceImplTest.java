package com.frauddetection.transaction.service;

import com.frauddetection.transaction.dto.CreateTransactionRequest;
import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.entity.FraudStatus;
import com.frauddetection.transaction.entity.Transaction;
import com.frauddetection.transaction.exception.TransactionNotFoundException;
import com.frauddetection.transaction.kafka.TransactionEventProducer;
import com.frauddetection.transaction.repository.TransactionRepository;
import com.frauddetection.transaction.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionServiceImplTest {

    @Test
    void shouldSaveTransactionAndReturnResponse() {
        TransactionRepository repository = mock(TransactionRepository.class);
        TransactionEventProducer producer = mock(TransactionEventProducer.class);

        TransactionServiceImpl service =
                new TransactionServiceImpl(repository, producer);

        CreateTransactionRequest request = new CreateTransactionRequest(
                "acc-1001",
                new BigDecimal("250.00"),
                "INR",
                Instant.parse("2026-12-05T10:00:00Z")
        );

        UUID transactionId = UUID.randomUUID();

        when(repository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(transactionId);
            return transaction;
        });

        TransactionResponse response = service.createTransaction(request);

        ArgumentCaptor<Transaction> captor =
                ArgumentCaptor.forClass(Transaction.class);

        verify(repository).save(captor.capture());

        Transaction savedEntity = captor.getValue();

        assertEquals(request.accountId(), savedEntity.getAccountId());
        assertEquals(request.amount(), savedEntity.getAmount());
        assertEquals(request.currency(), savedEntity.getCurrency());
        assertEquals(request.transactionTime(), savedEntity.getTransactionTime());

        assertEquals(transactionId, response.id());
        assertEquals(request.accountId(), response.accountId());
        assertEquals(request.amount(), response.amount());
        assertEquals(request.currency(), response.currency());
        assertEquals(request.transactionTime(), response.transactionTime());

        verify(producer).publish(response);
    }

    @Test
    void shouldThrowExceptionWhenTransactionNotFound() {
        TransactionRepository repository = mock(TransactionRepository.class);
        TransactionEventProducer producer = mock(TransactionEventProducer.class);

        TransactionServiceImpl service =
                new TransactionServiceImpl(repository, producer);

        UUID transactionId = UUID.randomUUID();

        when(repository.findById(transactionId)).thenReturn(Optional.empty());

        assertThrows(
                TransactionNotFoundException.class,
                () -> service.getTransactionById(transactionId)
        );

        verify(repository).findById(transactionId);
        verifyNoInteractions(producer);
    }

    @Test
    void shouldReturnPaginatedTransactionResponses() {
        TransactionRepository repository = mock(TransactionRepository.class);
        TransactionEventProducer producer = mock(TransactionEventProducer.class);

        TransactionServiceImpl service =
                new TransactionServiceImpl(repository, producer);

        Pageable pageable = PageRequest.of(0, 10);

        Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setAccountId("acc-1001");
        transaction.setAmount(new BigDecimal("250.00"));
        transaction.setCurrency("INR");
        transaction.setTransactionTime(Instant.parse("2026-12-05T10:00:00Z"));

        Page<Transaction> transactionPage =
                new PageImpl<>(List.of(transaction), pageable, 1);

        when(repository.findAll(pageable)).thenReturn(transactionPage);

        Page<TransactionResponse> response = service.getTransactions(pageable);

        assertEquals(1, response.getTotalElements());
        assertEquals(transaction.getId(), response.getContent().get(0).id());
        assertEquals("acc-1001", response.getContent().get(0).accountId());
        assertEquals(
                new BigDecimal("250.00"),
                response.getContent().get(0).amount()
        );

        verify(repository).findAll(pageable);
        verifyNoInteractions(producer);
    }

    @Test
    void shouldReturnTransactionWhenFound() {
        TransactionRepository repository = mock(TransactionRepository.class);
        TransactionEventProducer producer = mock(TransactionEventProducer.class);

        TransactionServiceImpl service =
                new TransactionServiceImpl(repository, producer);

        UUID transactionId = UUID.randomUUID();

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setAccountId("acc-1001");
        transaction.setAmount(new BigDecimal("250.00"));
        transaction.setCurrency("INR");
        transaction.setTransactionTime(Instant.parse("2026-12-05T10:00:00Z"));

        when(repository.findById(transactionId)).thenReturn(Optional.of(transaction));

        TransactionResponse response = service.getTransactionById(transactionId);

        assertEquals(transactionId, response.id());
        assertEquals("acc-1001", response.accountId());
        assertEquals(new BigDecimal("250.00"), response.amount());
        assertEquals("INR", response.currency());
        assertEquals(transaction.getTransactionTime(), response.transactionTime());

        verify(repository).findById(transactionId);
        verifyNoInteractions(producer);
    }

    @Test
    void shouldReturnTransactionsByFraudStatus() {
        TransactionRepository repository = mock(TransactionRepository.class);
        TransactionEventProducer producer = mock(TransactionEventProducer.class);

        TransactionServiceImpl service =
                new TransactionServiceImpl(repository, producer);

        Pageable pageable = PageRequest.of(0, 10);

        Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setAccountId("acc-1001");
        transaction.setAmount(new BigDecimal("250.00"));
        transaction.setCurrency("INR");
        transaction.setTransactionTime(Instant.parse("2026-12-05T10:00:00Z"));
        transaction.setFraudStatus(FraudStatus.FLAGGED);

        Page<Transaction> transactionPage =
                new PageImpl<>(List.of(transaction), pageable, 1);

        when(repository.findByFraudStatus(FraudStatus.FLAGGED, pageable))
                .thenReturn(transactionPage);

        Page<TransactionResponse> response =
                service.getTransactionByFraudStatus(FraudStatus.FLAGGED, pageable);

        assertEquals(1, response.getTotalElements());
        assertEquals(transaction.getId(), response.getContent().get(0).id());
        assertEquals("acc-1001", response.getContent().get(0).accountId());

        verify(repository).findByFraudStatus(FraudStatus.FLAGGED, pageable);
        verifyNoInteractions(producer);
    }
}