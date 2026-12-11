package com.smartpark.app.repository;


import com.smartpark.app.entity.Booking;
import org.springframework.stereotype.Repository;
import com.smartpark.app.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByBookingReference(String bookingReference);

    Optional<Booking> findByBookingReference(String bookingReference);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findByUserIdAndBookingStatusInOrderByCreatedAtDesc(
            Long userId, List<BookingStatus> statuses);

    @Query("""
        SELECT COUNT(b) > 0
        FROM Booking b
        WHERE b.parkingSlot.id = :slotId
          AND b.bookingStatus IN :statuses
          AND b.startTime < :endTime
          AND b.endTime > :startTime
    """)
    boolean hasOverlappingBooking(
            @Param("slotId") Long slotId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("statuses") List<BookingStatus> statuses
    );

    @Query("""
        SELECT b FROM Booking b
        WHERE b.user.id = :userId
          AND b.bookingStatus IN :statuses
        ORDER BY b.createdAt DESC
    """)
    List<Booking> findHistory(
            @Param("userId") Long userId,
            @Param("statuses") List<BookingStatus> statuses
    );
}