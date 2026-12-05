package com.frauddetection.transaction.kafka;

import com.frauddetection.transaction.HighValueTransactionRule;
import com.frauddetection.transaction.dto.TransactionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class TransactionEventConsumer {

    private final ObjectMapper objectMapper;
    private final HighValueTransactionRule highValueTransactionRule = new HighValueTransactionRule(new BigDecimal("50000"));


    @KafkaListener(
            topics = "${app.kafka.topic.transactions-raw}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(String message){
        try{
            TransactionResponse transaction = objectMapper.readValue(message, TransactionResponse.class);
            boolean suspicious = highValueTransactionRule.isSuspicious(transaction.amount());

            if(suspicious){
                System.out.println("Suspicious transaction detected: " + transaction);
            }
            else{
                System.out.println("Transaction is not suspicious: " + transaction);
            }
        }catch (JacksonException e){
            System.out.println("Could not deserialize transaction event: " + e.getMessage());
        }
    }
}
