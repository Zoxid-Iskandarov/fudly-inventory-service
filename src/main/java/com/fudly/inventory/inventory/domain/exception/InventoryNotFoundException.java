package com.fudly.inventory.inventory.domain.exception;

import com.fudly.inventory.shared.exception.NotFoundException;

import java.util.UUID;

public class InventoryNotFoundException extends NotFoundException {
    public InventoryNotFoundException(UUID listingId) {
        super("Inventory not found for listingId=%s".formatted(listingId));
    }
}
