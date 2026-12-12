package com.frauddetection.transaction.kafka;

import com.frauddetection.transaction.dto.TransactionResponse;
import com.frauddetection.transaction.service.TransactionProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class TransactionEventConsumer {

    private final ObjectMapper objectMapper;
    private final TransactionProcessingService transactionProcessingService;

    @KafkaListener(
            topics = "${app.kafka.topic.transactions-raw}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(String message) throws JacksonException {

        TransactionResponse event =
                objectMapper.readValue(message, TransactionResponse.class);

        transactionProcessingService.process(event);
    }
}
