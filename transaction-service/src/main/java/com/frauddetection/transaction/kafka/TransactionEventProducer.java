package com.frauddetection.transaction.kafka;

import com.frauddetection.transaction.dto.TransactionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class TransactionEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topic.transactions-raw}")
    private String topic;

    public void publish(TransactionResponse transaction){
        try{
            String message = objectMapper.writeValueAsString(transaction);
            kafkaTemplate.send(topic, transaction.id().toString(), message);
        }catch (JacksonException e){
            throw new IllegalStateException("Failed to serialize transaction event", e);
        }
    }

}
