package com.fudly.inventory.reservation.domain.repository;

import com.fudly.inventory.reservation.domain.model.Reservation;
import com.fudly.inventory.reservation.domain.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    @Query("""
            select r from Reservation r
            where r.inventory.listingId = :listingId and r.status = :status
            """)
    List<Reservation> findAllByListingIdAndStatus(
            @Param("listingId") UUID listingId,
            @Param("status") ReservationStatus status);

    @Query("""
            select distinct r.orderId from Reservation r
            where r.inventory.listingId = :listingId and r.status = :status
            order by r.orderId
            """)
    List<UUID> findOrderIdsByListingIdAndStatus(
            @Param("listingId") UUID listingId,
            @Param("status") ReservationStatus status);

    @Query("""
            select r from Reservation r
            join fetch r.inventory
            where r.orderId = :orderId and r.status = :status
            """)
    List<Reservation> findAllByOrderIdAndStatus(
            @Param("orderId") UUID orderId,
            @Param("status") ReservationStatus status);
}
