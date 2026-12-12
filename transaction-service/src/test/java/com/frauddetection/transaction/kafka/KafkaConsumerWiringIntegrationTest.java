
package com.frauddetection.transaction.kafka;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.test.context.EmbeddedKafka;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = {
        "spring.kafka.listener.auto-startup=false"
})
@EmbeddedKafka(
        partitions = 1,
        topics = {
                "transactions.raw",
                "transactions.raw.DLT"
        },
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
class KafkaConsumerWiringIntegrationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private KafkaListenerEndpointRegistry registry;

    @Test
    void shouldLoadKafkaReliabilityBeans() {

        assertNotNull(
                applicationContext.getBean(DefaultErrorHandler.class)
        );

        assertNotNull(
                applicationContext.getBean(
                        DeadLetterPublishingRecoverer.class
                )
        );

        assertNotNull(
                applicationContext.getBean(
                        "kafkaListenerContainerFactory",
                        ConcurrentKafkaListenerContainerFactory.class
                )
        );
    }

    @Test
    void shouldRegisterKafkaListenerContainer() {

        assertFalse(
                registry.getListenerContainers().isEmpty(),
                "Kafka listener container should be registered"
        );
    }
}
