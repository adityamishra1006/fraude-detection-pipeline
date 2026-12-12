
package com.frauddetection.transaction.kafka;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

import org.junit.jupiter.api.Test;

import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.util.backoff.FixedBackOff;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@EmbeddedKafka(
        partitions = 1,
        topics = {"retry-test", "retry-test.DLT"}
)
class KafkaRetryIntegrationTest {

    @Test
    void shouldRetryThreeTimesAndPublishToDlt(
            EmbeddedKafkaBroker embeddedKafka) throws Exception {

        String topic = "retry-test";
        String dltTopic = "retry-test.DLT";

        // 1. Configure Kafka producer
        Map<String, Object> producerProps =
                KafkaTestUtils.producerProps(embeddedKafka);

        var producerFactory = new DefaultKafkaProducerFactory<>(
                producerProps,
                new StringSerializer(),
                new StringSerializer()
        );

        KafkaTemplate<String, String> kafkaTemplate =
                new KafkaTemplate<>(producerFactory);

        // 2. Track how many times the consumer attempts processing
        AtomicInteger attempts = new AtomicInteger();

        // 3. Configure Dead Letter Publishing Recoverer
        DeadLetterPublishingRecoverer recoverer =
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate,
                        (record, exception) ->
                                new TopicPartition(
                                        dltTopic,
                                        record.partition()
                                )
                );

        // 4. Configure retry: 3 retries, 100 ms interval
        DefaultErrorHandler errorHandler =
                new DefaultErrorHandler(
                        recoverer,
                        new FixedBackOff(100L, 3L)
                );

        // 5. Configure Kafka consumer
        Map<String, Object> consumerProps =
                KafkaTestUtils.consumerProps(
                        embeddedKafka,
                        "retry-test-group",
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

        var consumerFactory =
                new DefaultKafkaConsumerFactory<String, String>(
                        consumerProps
                );

        // 6. Create a listener that deliberately fails
        ContainerProperties containerProperties =
                new ContainerProperties(topic);

        containerProperties.setGroupId("retry-test-group");

        containerProperties.setMessageListener(
                (org.springframework.kafka.listener.MessageListener<String, String>)
                        record -> {
                            attempts.incrementAndGet();

                            throw new IllegalStateException(
                                    "Simulated processing failure"
                            );
                        }
        );

        containerProperties.setAckMode(
                ContainerProperties.AckMode.RECORD
        );

        // 7. Create listener container and attach error handler
        ConcurrentMessageListenerContainer<String, String> container =
                new ConcurrentMessageListenerContainer<>(
                        consumerFactory,
                        containerProperties
                );

        container.setCommonErrorHandler(errorHandler);
        container.setAutoStartup(false);

        try {
            container.start();

            ContainerTestUtils.waitForAssignment(container, 1);

            // 8. Create consumer for Dead Letter Topic
            Map<String, Object> dltConsumerProps =
                    KafkaTestUtils.consumerProps(
                            embeddedKafka,
                            "dlt-test-group",
                            false
                    );

            dltConsumerProps.put(
                    ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                    StringDeserializer.class
            );

            dltConsumerProps.put(
                    ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                    StringDeserializer.class
            );

            try (Consumer<String, String> dltConsumer =
                         new KafkaConsumer<>(dltConsumerProps)) {

                dltConsumer.subscribe(List.of(dltTopic));

                // Ensure DLT consumer is assigned before publishing
                dltConsumer.poll(Duration.ofMillis(200));

                // 9. Publish a test message
                kafkaTemplate.send(
                        new ProducerRecord<>(
                                topic,
                                "key-1",
                                "test-message"
                        )
                ).get();

                // 10. Wait for the failed message in DLT
                long deadline =
                        System.currentTimeMillis() + 15000;

                ConsumerRecord<String, String> dltRecord = null;

                while (System.currentTimeMillis() < deadline
                        && dltRecord == null) {

                    var records =
                            dltConsumer.poll(Duration.ofMillis(500));

                    if (!records.isEmpty()) {
                        dltRecord = records.iterator().next();
                    }
                }

                // 11. Verify results
                assertNotNull(
                        dltRecord,
                        "Failed message should reach DLT"
                );

                assertEquals(
                        "test-message",
                        dltRecord.value()
                );

                assertEquals(
                        4,
                        attempts.get(),
                        "Expected 1 initial attempt + 3 retries"
                );
            }

        } finally {
            container.stop();
            producerFactory.destroy();
        }
    }
}
