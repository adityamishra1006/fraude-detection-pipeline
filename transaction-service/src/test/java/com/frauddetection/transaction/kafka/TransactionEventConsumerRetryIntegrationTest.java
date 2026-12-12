package com.frauddetection.transaction.kafka;

import com.frauddetection.transaction.service.TransactionProcessingService;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {
        "spring.kafka.listener.auto-startup=true",
        "spring.kafka.consumer.auto-offset-reset=earliest",
        "spring.kafka.consumer.group-id=transaction-retry-integration-test",
        "spring.kafka.listener.missing-topics-fatal=false"
})
@EmbeddedKafka(
        partitions = 1,
        topics = {
                "transactions.raw",
                "transactions.raw.DLT"
        },
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
class TransactionEventConsumerRetryIntegrationTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @MockitoSpyBean
    private TransactionProcessingService transactionProcessingService;

    @Test
    void shouldRetryTransactionProcessingAndPublishToDlt()
            throws Exception {

        String message = """
                {
                    "id": "00000000-0000-0000-0000-000000000001",
                    "accountId": "acc-1001",
                    "amount": 60000,
                    "currency": "INR",
                    "transactionTime": "2026-12-12T10:00:00Z",
                    "fraudStatus": "PENDING",
                    "fraudReason": null
                }
                """;

        doThrow(new IllegalStateException("Simulated processing failure"))
                .when(transactionProcessingService)
                .process(any());

        Map<String, Object> consumerProps =
                KafkaTestUtils.consumerProps(
                        embeddedKafka,
                        "dlt-verification-group",
                        false
                );

        consumerProps.put(
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class
        );

        consumerProps.put(
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class
        );

        try (Consumer<String, String> dltConsumer =
                     new KafkaConsumer<>(consumerProps)) {

            embeddedKafka.consumeFromAnEmbeddedTopic(
                    dltConsumer,
                    "transactions.raw.DLT"
            );

            kafkaTemplate.send(
                    new ProducerRecord<>(
                            "transactions.raw",
                            "retry-test-key",
                            message
                    )
            ).get(10, TimeUnit.SECONDS);

            ConsumerRecord<String, String> dltRecord = null;

            long deadline = System.currentTimeMillis() + 20000;

            while (System.currentTimeMillis() < deadline
                    && dltRecord == null) {

                var records = dltConsumer.poll(Duration.ofMillis(500));

                if (!records.isEmpty()) {
                    dltRecord = records.iterator().next();
                }
            }

            assertNotNull(
                    dltRecord,
                    "Failed transaction event should reach DLT"
            );

            assertEquals(message, dltRecord.value());

            verify(transactionProcessingService, times(4))
                    .process(any());
        }
    }
}
