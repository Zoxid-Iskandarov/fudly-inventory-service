package com.fudly.inventory.inventory.domain.repository;

import com.fudly.inventory.inventory.domain.model.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    @Modifying
    @Query(value = """
            INSERT INTO inventory (listing_id, available_quantity, reserved_quantity, status, expires_at)
            VALUES (:listingId, :initialQuantity, 0, :status, :expiresAt)
            ON CONFLICT (listing_id) DO NOTHING
            """, nativeQuery = true)
    void insertIfAbsent(
            @Param("listingId") UUID listingId,
            @Param("initialQuantity") int initialQuantity,
            @Param("status") String status,
            @Param("expiresAt") Instant expiresAt);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Inventory i where i.listingId = :listingId")
    Optional<Inventory> findByIdForUpdate(@Param("listingId") UUID listingId);
}
