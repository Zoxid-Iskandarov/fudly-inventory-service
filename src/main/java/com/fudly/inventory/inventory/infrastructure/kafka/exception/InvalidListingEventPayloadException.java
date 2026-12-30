package com.fudly.inventory.inventory.infrastructure.kafka.exception;

import java.util.UUID;

public class InvalidListingEventPayloadException extends RuntimeException {
    public InvalidListingEventPayloadException(UUID eventId, String eventType, Throwable cause) {
        super("Invalid payload for listing event %s (eventId=%s)".formatted(eventType, eventId), cause);
    }
}
