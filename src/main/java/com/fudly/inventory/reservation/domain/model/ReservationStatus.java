package com.fudly.inventory.reservation.domain.model;

public enum ReservationStatus {
    ACTIVE,
    CONFIRMED,
    RELEASED,
    EXPIRED;

    public boolean canTransitionTo(ReservationStatus target) {
        return switch (this) {
            case ACTIVE -> target == CONFIRMED || target == RELEASED || target == EXPIRED;
            case CONFIRMED, RELEASED, EXPIRED -> false;
        };
    }
}
