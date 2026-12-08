package com.frauddetection.transaction.kafka;

import com.frauddetection.transaction.HighValueTransactionRule;
import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.entity.FraudAlert;
import com.frauddetection.transaction.entity.FraudStatus;
import com.frauddetection.transaction.entity.Transaction;
import com.frauddetection.transaction.repository.FraudAlertRepository;
import com.frauddetection.transaction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;

@Component
public class TransactionEventConsumer {

    private final ObjectMapper objectMapper;
    private final TransactionRepository transactionRepository;
    private final HighValueTransactionRule highValueTransactionRule;
    private final BigDecimal threshold;
    private final FraudAlertRepository fraudAlertRepository;

    public TransactionEventConsumer(
            ObjectMapper objectMapper,
            TransactionRepository transactionRepository,
            @Value("${app.fraud.high-value-threshold}") BigDecimal threshold, FraudAlertRepository fraudAlertRepository
    ){
        this.objectMapper = objectMapper;
        this.transactionRepository = transactionRepository;
        this.threshold = threshold;
        this.highValueTransactionRule = new HighValueTransactionRule(threshold);
        this.fraudAlertRepository = fraudAlertRepository;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.transactions-raw}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(String message){
        try{
            TransactionResponse event = objectMapper.readValue(message, TransactionResponse.class);
            Transaction transaction = transactionRepository.findById(event.id())
                    .orElseThrow(() -> new IllegalStateException("Transaction not found: " + event.id()));

            boolean suspicious = highValueTransactionRule.isSuspicious(event.amount());

            if(suspicious){
                transaction.setFraudStatus(FraudStatus.FLAGGED);
                transaction.setFraudReason("Transaction amount exceeds " + threshold);
                System.out.println("Suspicious Transaction detected: " + event);
            }
            else{
                transaction.setFraudStatus(FraudStatus.CLEAR);
                transaction.setFraudReason(null);
                System.out.println("Transaction is not suspicious: " + transaction);
            }

            transaction.setFraudCheckedAt(Instant.now());
            transactionRepository.save(transaction);

            if(suspicious && !fraudAlertRepository.existsByTransaction_Id(transaction.getId())){
                FraudAlert alert = new FraudAlert();
                alert.setTransaction(transaction);
                alert.setReason(transaction.getFraudReason());

                fraudAlertRepository.save(alert);
            }

        }catch (JacksonException e){
            System.out.println("Could not deserialize transaction event: " + e.getMessage());
        }
    }
}
