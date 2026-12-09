
package com.smartpark.app.service;

import com.smartpark.app.dto.BookingRequest;
import com.smartpark.app.dto.BookingHistoryResponse;
import com.smartpark.app.dto.BookingResponse;
import com.smartpark.app.entity.*;
import com.smartpark.app.repository.BookingRepository;
import com.smartpark.app.repository.UserRepository;
import com.smartpark.app.repository.VehicleRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final EntityManager entityManager;
    private final AvailabilityService availabilityService;

    @Value("${smartpark.booking.hourly-rate:50}")
    private BigDecimal hourlyRate;

    private static final List<BookingStatus> BLOCKING_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    // CREATE BOOKING
    @Transactional
    public BookingResponse createBooking(
            BookingRequest request, String userEmail) {

        availabilityService.validateTime(
                request.startTime(), request.endTime());

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() ->
                        new RuntimeException("Vehicle not found"));

        // Check vehicle ownership
        if (vehicle.getUser() == null ||
                !vehicle.getUser().getId().equals(user.getId())) {

            throw new RuntimeException(
                    "You cannot book using another user's vehicle");
        }

        // Lock parking slot
        ParkingSlot slot = entityManager.find(
                ParkingSlot.class,
                request.parkingSlotId(),
                LockModeType.PESSIMISTIC_WRITE
        );

        if (slot == null) {
            throw new RuntimeException("Parking slot not found");
        }

        // Check slot availability
        if (!"AVAILABLE".equalsIgnoreCase(slot.getSlotStatus())) {
            throw new RuntimeException(
                    "Parking slot is not available");
        }

        // Check overlapping bookings
        boolean overlapping =
                bookingRepository.hasOverlappingBooking(
                        slot.getId(),
                        request.startTime(),
                        request.endTime(),
                        BLOCKING_STATUSES
                );

        if (overlapping) {
            throw new RuntimeException(
                    "Parking slot is already booked for this time");
        }

        // Calculate booking amount
        BigDecimal amount = calculateAmount(
                request.startTime(), request.endTime());

        // Create booking
        Booking booking = Booking.builder()
                .bookingReference(generateBookingReference())
                .user(user)
                .vehicle(vehicle)
                .parkingSlot(slot)
                .startTime(request.startTime())
                .endTime(request.endTime())
                .bookingStatus(BookingStatus.PENDING)
                .totalAmount(amount)
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        return toResponse(savedBooking);
    }

    // GET SINGLE BOOKING
    public BookingResponse getBooking(
            Long bookingId, String userEmail) {

        User user = getUser(userEmail);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        checkOwnership(booking, user);

        return toResponse(booking);
    }

    // GET MY BOOKINGS
    public List<BookingResponse> getMyBookings(String userEmail) {

        User user = getUser(userEmail);

        return bookingRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // GET BOOKING HISTORY
    public List<BookingHistoryResponse> getBookingHistory(
            String userEmail) {

        User user = getUser(userEmail);

        return bookingRepository
                .findHistory(user.getId(), List.of(
                        BookingStatus.CONFIRMED,
                        BookingStatus.CANCELLED,
                        BookingStatus.COMPLETED,
                        BookingStatus.EXPIRED
                ))
                .stream()
                .map(booking -> new BookingHistoryResponse(
                        booking.getId(),
                        booking.getBookingReference(),
                        booking.getParkingSlot().getId(),
                        booking.getStartTime(),
                        booking.getEndTime(),
                        booking.getBookingStatus(),
                        booking.getTotalAmount(),
                        booking.getCreatedAt()
                ))
                .toList();
    }

    // CANCEL BOOKING
    @Transactional
    public BookingResponse cancelBooking(
            Long bookingId, String userEmail) {

        User user = getUser(userEmail);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        checkOwnership(booking, user);

        if (booking.getBookingStatus() != BookingStatus.PENDING &&
                booking.getBookingStatus() != BookingStatus.CONFIRMED) {

            throw new RuntimeException(
                    "This booking cannot be cancelled");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);

        return toResponse(bookingRepository.save(booking));
    }

    // GET BOOKING BY REFERENCE
    public BookingResponse getByReference(
            String reference, String userEmail) {

        User user = getUser(userEmail);

        Booking booking = bookingRepository
                .findByBookingReference(reference)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        checkOwnership(booking, user);

        return toResponse(booking);
    }

    /*
     * Member 4 should call this method only after payment
     * has been successfully verified.
     */
    @Transactional
    public BookingResponse confirmAfterSuccessfulPayment(
            String bookingReference) {

        Booking booking = bookingRepository
                .findByBookingReference(bookingReference)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new RuntimeException(
                    "Only pending bookings can be confirmed");
        }

        booking.setBookingStatus(BookingStatus.CONFIRMED);

        return toResponse(bookingRepository.save(booking));
    }

    // GET USER
    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // CHECK BOOKING OWNERSHIP
    private void checkOwnership(Booking booking, User user) {

        if (!booking.getUser().getId().equals(user.getId())) {

            throw new RuntimeException(
                    "You are not allowed to access this booking");
        }
    }

    // CALCULATE AMOUNT
    private BigDecimal calculateAmount(
            LocalDateTime start, LocalDateTime end) {

        long minutes = Duration.between(start, end).toMinutes();

        BigDecimal hours = BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 2,
                        RoundingMode.CEILING);

        return hours.multiply(hourlyRate)
                .setScale(2, RoundingMode.HALF_UP);
    }

    // GENERATE BOOKING REFERENCE
    private String generateBookingReference() {

        return "SP-" +
                UUID.randomUUID().toString()
                        .replace("-", "")
                        .substring(0, 12)
                        .toUpperCase();
    }

    // CONVERT TO RESPONSE
    private BookingResponse toResponse(Booking booking) {

        return new BookingResponse(
                booking.getId(),
                booking.getBookingReference(),
                booking.getVehicle().getId(),
                booking.getParkingSlot().getId(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getBookingStatus(),
                booking.getTotalAmount()
        );
    }
}
