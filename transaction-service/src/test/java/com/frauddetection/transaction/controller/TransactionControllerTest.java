package com.frauddetection.transaction.controller;

import com.frauddetection.transaction.entity.Transaction;
import com.frauddetection.transaction.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;


class TransactionControllerTest {

    @Test
    void createTransactionReturnsCreatedResponse(){
        TransactionService transactionService = mock(TransactionService.class);
        TransactionController controller = new TransactionController(transactionService);

        Transaction transaction = new Transaction();
        when(transactionService.createTransaction(transaction)).thenReturn(transaction);

        var response = controller.createTransaction(transaction);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(transaction, response.getBody());
        verify(transactionService).createTransaction(transaction);
    }

}
