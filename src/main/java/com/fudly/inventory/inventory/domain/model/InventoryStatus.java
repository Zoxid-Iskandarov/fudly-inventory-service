package com.fudly.inventory.inventory.domain.model;

public enum InventoryStatus {
    ACTIVE,
    CANCELLED;

    public boolean canTransitionTo(InventoryStatus target) {
        return switch (this) {
            case ACTIVE -> target == CANCELLED;
            case CANCELLED -> false;
        };
    }
}
