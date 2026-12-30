package com.fudly.inventory.inventory.infrastructure.kafka;

import com.fudly.common.EventEnvelope;
import com.fudly.common.listing.ListingCancelledEvent;
import com.fudly.common.listing.ListingCreatedEvent;
import com.fudly.common.listing.ListingEventType;
import com.fudly.common.listing.ListingExpirationChangedEvent;
import com.fudly.inventory.inventory.application.InventoryService;
import com.fudly.inventory.inventory.infrastructure.kafka.exception.InvalidListingEventPayloadException;
import com.fudly.inventory.inventory.infrastructure.kafka.exception.UnsupportedListingEventTypeException;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class ListingEventConsumer {
    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${app.kafka.listing-events-topic}")
    public void consume(EventEnvelope envelope) {
        ListingEventType eventType = resolveEventType(envelope.type());

        switch (eventType) {
            case LISTING_CREATED -> handleListingCreated(envelope);
            case LISTING_EXPIRATION_CHANGED -> handleExpirationChanged(envelope);
            case LISTING_CANCELLED -> handleListingCancelled(envelope);
        }
    }

    private void handleListingCreated(EventEnvelope envelope) {
        inventoryService.createInventory(readPayload(envelope, ListingCreatedEvent.class));
    }

    private void handleExpirationChanged(EventEnvelope envelope) {
        inventoryService.changeExpiration(readPayload(envelope, ListingExpirationChangedEvent.class));
    }

    private void handleListingCancelled(EventEnvelope envelope) {
        inventoryService.cancelInventory(readPayload(envelope, ListingCancelledEvent.class));
    }

    private ListingEventType resolveEventType(String eventType) {
        return Arrays.stream(ListingEventType.values())
                .filter(type -> Objects.equals(type.value(), eventType))
                .findFirst()
                .orElseThrow(() -> new UnsupportedListingEventTypeException(eventType));
    }

    private <T> T readPayload(EventEnvelope envelope, Class<T> payloadType) {
        try {
            return objectMapper.treeToValue(envelope.payload(), payloadType);
        } catch (JacksonException | IllegalArgumentException exception) {
            throw new InvalidListingEventPayloadException(envelope.eventId(), envelope.type(), exception);
        }
    }
}
