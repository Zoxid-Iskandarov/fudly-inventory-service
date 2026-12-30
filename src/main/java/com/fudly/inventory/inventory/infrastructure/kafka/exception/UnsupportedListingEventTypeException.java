package com.fudly.inventory.inventory.infrastructure.kafka.exception;

public class UnsupportedListingEventTypeException extends RuntimeException {
    public UnsupportedListingEventTypeException(String eventType) {
        super("Unsupported listing event type: %s".formatted(eventType));
    }
}
