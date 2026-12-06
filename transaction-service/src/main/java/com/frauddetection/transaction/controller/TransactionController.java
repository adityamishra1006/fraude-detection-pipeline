package com.frauddetection.transaction.controller;

import com.frauddetection.transaction.dto.CreateTransactionRequest;
import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.entity.FraudStatus;
import com.frauddetection.transaction.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(@Valid @RequestBody CreateTransactionRequest request){
        TransactionResponse response = transactionService.createTransaction(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable UUID id){
        TransactionResponse response = transactionService.getTransactionById(id);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping
    public ResponseEntity<Page<TransactionResponse>> getTransactions(Pageable pageable){
        return ResponseEntity.ok(transactionService.getTransactions(pageable));
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<Page<TransactionResponse>> getTransactionsByAccountId(@PathVariable String accountId, Pageable pageable){
        return ResponseEntity.ok(transactionService.getTransactionsByAccountId(accountId, pageable));
    }

    @GetMapping("/date-range")
    public ResponseEntity<Page<TransactionResponse>> getTransactionByDateRange(
            @RequestParam Instant startTime,
            @RequestParam Instant endTime,
            Pageable pageable
            ){
        return ResponseEntity.ok(transactionService.getTransactionsByDateRange(startTime, endTime, pageable));
    }

    @GetMapping("/account/{accountId}/date-range")
    public ResponseEntity<Page<TransactionResponse>> getTransactionsByAccountIdAndDateRange(@PathVariable String accountId, @RequestParam Instant startTime, @RequestParam Instant endTime, Pageable pageable){
        Page<TransactionResponse> transactions = transactionService.getTransactionsByAccountAndDateRange(
                accountId, startTime, endTime, pageable
        );
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/fraud-status")
    public ResponseEntity<Page<TransactionResponse>> getTransactionsByFraudStatus(@RequestParam FraudStatus fraudStatus, Pageable pageable){
        return ResponseEntity.ok(transactionService.getTransactionByFraudStatus(fraudStatus, pageable));
    }
}
