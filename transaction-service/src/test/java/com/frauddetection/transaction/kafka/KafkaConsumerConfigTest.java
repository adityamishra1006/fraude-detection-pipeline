
package com.frauddetection.transaction.kafka;

import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class KafkaConsumerConfigTest {

    private final KafkaConsumerConfig config = new KafkaConsumerConfig();

    @Test
    void shouldCreateDeadLetterPublishingRecoverer() {
        KafkaTemplate<String, String> kafkaTemplate =
                mock(KafkaTemplate.class);

        DeadLetterPublishingRecoverer recoverer =
                config.deadLetterPublishingRecoverer(
                        kafkaTemplate,
                        "transactions.raw.DLT"
                );

        assertNotNull(recoverer);
    }

    @Test
    void shouldCreateKafkaErrorHandler() {
        DeadLetterPublishingRecoverer recoverer =
                mock(DeadLetterPublishingRecoverer.class);

        DefaultErrorHandler errorHandler =
                config.kafkaErrorHandler(recoverer);

        assertNotNull(errorHandler);
    }



    @Test
    void shouldCreateKafkaListenerContainerFactory() {
        ConsumerFactory<String, String> consumerFactory =
                mock(ConsumerFactory.class);

        DefaultErrorHandler errorHandler =
                mock(DefaultErrorHandler.class);

        ConcurrentKafkaListenerContainerFactory<String, String> factory =
                config.kafkaListenerContainerFactory(
                        consumerFactory,
                        errorHandler
                );

        assertNotNull(factory);
    }
}
