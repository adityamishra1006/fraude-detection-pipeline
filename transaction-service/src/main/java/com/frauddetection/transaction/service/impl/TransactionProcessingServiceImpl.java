package com.frauddetection.transaction.service.impl;

import com.frauddetection.transaction.HighValueTransactionRule;
import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.entity.FraudAlert;
import com.frauddetection.transaction.entity.FraudStatus;
import com.frauddetection.transaction.entity.Transaction;
import com.frauddetection.transaction.repository.FraudAlertRepository;
import com.frauddetection.transaction.repository.TransactionRepository;
import com.frauddetection.transaction.service.TransactionProcessingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class TransactionProcessingServiceImpl implements TransactionProcessingService {

    private final TransactionRepository transactionRepository;
    private final FraudAlertRepository fraudAlertRepository;
    private final HighValueTransactionRule highValueTransactionRule;
    private final BigDecimal threshold;

    public TransactionProcessingServiceImpl(
            TransactionRepository transactionRepository,
            FraudAlertRepository fraudAlertRepository,
            HighValueTransactionRule highValueTransactionRule,
            @Value("${app.fraud.high-value-threshold}") BigDecimal threshold
    ) {
        this.transactionRepository = transactionRepository;
        this.fraudAlertRepository = fraudAlertRepository;
        this.highValueTransactionRule = highValueTransactionRule;
        this.threshold = threshold;
    }


    @Override
    @Transactional
    public void process(TransactionResponse event) {
        Transaction transaction = transactionRepository.findById(event.id())
                .orElseThrow(() -> new IllegalStateException(
                        "Transaction with id " + event.id() + " not found."
                ));

        boolean suspicious =
                highValueTransactionRule.isSuspicious(event.amount());

        if (suspicious){
            transaction.setFraudStatus(FraudStatus.FLAGGED);
            transaction.setFraudReason("Transaction amount exceeds " + threshold);
        } else{
            transaction.setFraudStatus(FraudStatus.CLEAR);
            transaction.setFraudReason(null);
        }

        transaction.setFraudCheckedAt(Instant.now());
        transactionRepository.save(transaction);

        if(suspicious &&
                !fraudAlertRepository.existsByTransaction_Id(transaction.getId())){
            FraudAlert alert = new FraudAlert();
            alert.setTransaction(transaction);
            alert.setReason(transaction.getFraudReason());

            fraudAlertRepository.save(alert);
        }
    }
}
