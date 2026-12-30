package com.fudly.inventory.inventory.application;

import com.fudly.common.listing.ListingCancelledEvent;
import com.fudly.common.listing.ListingCreatedEvent;
import com.fudly.common.listing.ListingExpirationChangedEvent;
import com.fudly.inventory.inventory.domain.exception.InventoryNotFoundException;
import com.fudly.inventory.inventory.domain.model.Inventory;
import com.fudly.inventory.inventory.domain.model.InventoryStatus;
import com.fudly.inventory.inventory.domain.repository.InventoryRepository;
import com.fudly.inventory.reservation.domain.model.Reservation;
import com.fudly.inventory.reservation.domain.model.ReservationStatus;
import com.fudly.inventory.reservation.domain.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public void createInventory(ListingCreatedEvent event) {
        inventoryRepository.insertIfAbsent(
                event.listingId(),
                event.initialQuantity(),
                InventoryStatus.ACTIVE.name(),
                toDatabasePrecision(event.expiresAt()));
    }

    @Transactional
    public void changeExpiration(ListingExpirationChangedEvent event) {
        Inventory inventory = getInventoryForUpdateOrThrow(event.listingId());
        Instant currentExpiresAt = inventory.getExpiresAt();
        Instant newExpiresAt = toDatabasePrecision(event.expiresAt());

        if (inventory.getStatus() == InventoryStatus.CANCELLED || currentExpiresAt.equals(newExpiresAt)) return;
        if (newExpiresAt.isBefore(currentExpiresAt)) {
            shortenReservationsExpiringAfter(event.listingId(), newExpiresAt);
        }

        inventory.setExpiresAt(newExpiresAt);
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void cancelInventory(ListingCancelledEvent event) {
        Inventory inventory = getInventoryForUpdateOrThrow(event.listingId());

        if (inventory.getStatus() == InventoryStatus.CANCELLED) return;

        inventory.setStatus(InventoryStatus.CANCELLED);

        List<UUID> affectedOrderIds = reservationRepository.findOrderIdsByListingIdAndStatus(
                event.listingId(), ReservationStatus.ACTIVE);

        for (UUID orderId : affectedOrderIds) {
            releaseActiveReservationsForOrder(orderId);
        }
    }

    private void shortenReservationsExpiringAfter(UUID listingId, Instant listingExpiresAt) {
        List<Reservation> activeReservations = reservationRepository.findAllByListingIdAndStatus(
                listingId, ReservationStatus.ACTIVE);

        for (Reservation reservation : activeReservations) {
            if (reservation.getExpiresAt().isAfter(listingExpiresAt)) {
                reservation.setExpiresAt(listingExpiresAt);
            }
        }
    }

    private void releaseActiveReservationsForOrder(UUID orderId) {
        List<Reservation> activeReservations = reservationRepository.findAllByOrderIdAndStatus(
                orderId, ReservationStatus.ACTIVE);

        for (Reservation reservation : activeReservations) {
            reservation.release();
            reservation.getInventory().returnReservedQuantity(reservation.getQuantity());
        }
    }

    private Inventory getInventoryForUpdateOrThrow(UUID listingId) {
        return inventoryRepository.findByIdForUpdate(listingId)
                .orElseThrow(() -> new InventoryNotFoundException(listingId));
    }

    private Instant toDatabasePrecision(Instant instant) {
        return instant.truncatedTo(ChronoUnit.MICROS);
    }
}
