package com.fudly.inventory.config;

import com.fudly.inventory.inventory.domain.exception.InventoryNotFoundException;
import com.fudly.inventory.inventory.infrastructure.kafka.exception.InvalidListingEventPayloadException;
import com.fudly.inventory.inventory.infrastructure.kafka.exception.UnsupportedListingEventTypeException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<?, ?> kafkaTemplate, AppProperties appProperties) {
        AppProperties.Kafka.Retry retryProperties = appProperties.kafka().retry();
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(
                new DeadLetterPublishingRecoverer(kafkaTemplate),
                new FixedBackOff(retryProperties.interval().toMillis(), retryProperties.maxRetries()));
        errorHandler.addNotRetryableExceptions(
                UnsupportedListingEventTypeException.class,
                InvalidListingEventPayloadException.class,
                InventoryNotFoundException.class);

        return errorHandler;
    }
}
