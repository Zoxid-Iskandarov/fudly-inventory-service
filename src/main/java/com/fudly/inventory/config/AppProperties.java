package com.fudly.inventory.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Kafka kafka) {

    public record Kafka(Retry retry) {
        public record Retry(Duration interval, long maxRetries) {
        }
    }
}
