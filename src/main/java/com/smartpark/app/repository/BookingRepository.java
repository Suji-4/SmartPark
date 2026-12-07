
package com.smartpark.app.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.smartpark.app.entity.Booking;
import com.smartpark.app.entity.BookingStatus;

public interface BookingRepository
        extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingReference(String bookingReference);

    List<Booking> findByUser_Id(Long userId);

    List<Booking> findByUser_IdAndBookingStatus(
        Long userId,
        BookingStatus bookingStatus
    );

    List<Booking> findByParkingSlot_Id(Long parkingSlotId);

    @Query("""
        SELECT COUNT(b) > 0
        FROM Booking b
        WHERE b.parkingSlot.id = :slotId
        AND b.bookingStatus IN :statuses
        AND b.startTime < :endTime
        AND b.endTime > :startTime
    """)
    boolean existsOverlappingBooking(
        @Param("slotId") Long slotId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("statuses") List<BookingStatus> statuses
    );
}
