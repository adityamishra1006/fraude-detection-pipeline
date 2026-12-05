package com.frauddetection.transaction.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionEventConsumer {
    @KafkaListener(
            topics = "${app.kafka.topic.transactions-raw}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(String message){
        System.out.println("Received transaction event: " + message);
    }
}
