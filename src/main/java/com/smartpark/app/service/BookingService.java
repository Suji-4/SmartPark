
package com.smartpark.app.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartpark.app.dto.BookingRequest;
import com.smartpark.app.entity.Booking;
import com.smartpark.app.entity.BookingStatus;
import com.smartpark.app.entity.ParkingSlot;
import com.smartpark.app.entity.User;
import com.smartpark.app.entity.Vehicle;
import com.smartpark.app.repository.BookingRepository;
import com.smartpark.app.repository.ParkingSlotRepository;
import com.smartpark.app.repository.UserRepository;
import com.smartpark.app.repository.VehicleRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingSlotRepository parkingSlotRepository;

    private static final List<BookingStatus> ACTIVE_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    public BookingService(
            BookingRepository bookingRepository,
            UserRepository userRepository,
            VehicleRepository vehicleRepository,
            ParkingSlotRepository parkingSlotRepository) {

        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.parkingSlotRepository = parkingSlotRepository;
    }

    // Create booking
    @Transactional
    public Booking createBooking(BookingRequest request) {

        // Validate request
        if (request == null) {
            throw new RuntimeException("Booking details are required");
        }

        if (request.userId() == null
                || request.vehicleId() == null
                || request.parkingSlotId() == null) {

            throw new RuntimeException(
                    "User ID, Vehicle ID and Parking Slot ID are required");
        }

        if (request.startTime() == null || request.endTime() == null) {
            throw new RuntimeException(
                    "Start time and end time are required");
        }

        if (!request.endTime().isAfter(request.startTime())) {
            throw new RuntimeException(
                    "End time must be after start time");
        }

        if (!request.startTime().isAfter(LocalDateTime.now())) {
            throw new RuntimeException(
                    "Booking start time must be in the future");
        }

        // Find user
        User user = userRepository.findById(request.userId())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // Find vehicle
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() ->
                        new RuntimeException("Vehicle not found"));

        // Find parking slot
        ParkingSlot slot = parkingSlotRepository
                .findById(request.parkingSlotId())
                .orElseThrow(() ->
                        new RuntimeException("Parking slot not found"));

        // Check vehicle ownership
        if (vehicle.getUser() == null
                || !vehicle.getUser().getId().equals(user.getId())) {

            throw new RuntimeException(
                    "This vehicle does not belong to this user");
        }

        // Check physical parking slot status
        String slotStatus = slot.getSlotStatus();

        if (slotStatus == null
                || !slotStatus.equalsIgnoreCase("AVAILABLE")) {

            throw new RuntimeException(
                    "Parking slot is currently unavailable");
        }

        // Check vehicle type compatibility
        if (slot.getVehicleType() == null
                || vehicle.getVehicleType() == null
                || !slot.getVehicleType().equalsIgnoreCase(
                        vehicle.getVehicleType())) {

            throw new RuntimeException(
                    "Vehicle type does not match parking slot type");
        }

        // Check overlapping bookings
        boolean alreadyBooked =
                bookingRepository.existsOverlappingBooking(
                        slot.getId(),
                        request.startTime(),
                        request.endTime(),
                        ACTIVE_STATUSES);

        if (alreadyBooked) {
            throw new RuntimeException(
                    "Parking slot is already booked for this time");
        }

        // Create booking
        Booking booking = new Booking();

        booking.setBookingReference(
                "SP-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase());

        booking.setUser(user);
        booking.setVehicle(vehicle);
        booking.setParkingSlot(slot);
        booking.setStartTime(request.startTime());
        booking.setEndTime(request.endTime());
        booking.setBookingStatus(BookingStatus.PENDING);

        // Calculate parking fee
        BigDecimal amount = calculateFee(
                vehicle.getVehicleType(),
                request.startTime(),
                request.endTime());

        booking.setTotalAmount(amount);

        return bookingRepository.save(booking);
    }

    // Calculate parking fee
    private BigDecimal calculateFee(
            String vehicleType,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        long minutes = Duration.between(
                startTime, endTime).toMinutes();

        long hours = (long) Math.ceil(minutes / 60.0);

        BigDecimal hourlyRate;

        switch (vehicleType.toUpperCase()) {

            case "BIKE":
            case "TWO_WHEELER":
                hourlyRate = BigDecimal.valueOf(20);
                break;

            case "CAR":
                hourlyRate = BigDecimal.valueOf(40);
                break;

            case "SUV":
                hourlyRate = BigDecimal.valueOf(60);
                break;

            default:
                throw new RuntimeException("Invalid vehicle type");
        }

        return hourlyRate.multiply(BigDecimal.valueOf(hours));
    }

    // Get booking by ID
    public Booking getBookingById(Long id) {

        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));
    }

    // Get bookings of a user
    public List<Booking> getMyBookings(Long userId) {

        return bookingRepository.findByUser_Id(userId);
    }

    // Cancel booking
    @Transactional
    public Booking cancelBooking(Long id) {

        Booking booking = getBookingById(id);

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException(
                    "Booking is already cancelled");
        }

        if (booking.getBookingStatus() != BookingStatus.PENDING
                && booking.getBookingStatus() != BookingStatus.CONFIRMED) {

            throw new RuntimeException(
                    "This booking cannot be cancelled");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);

        return bookingRepository.save(booking);
    }

    // Check slot availability
    public boolean checkAvailability(
            Long slotId,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        if (slotId == null) {
            throw new RuntimeException(
                    "Parking slot ID is required");
        }

        if (startTime == null || endTime == null
                || !endTime.isAfter(startTime)) {

            throw new RuntimeException("Invalid booking time");
        }

        ParkingSlot slot = parkingSlotRepository.findById(slotId)
                .orElseThrow(() ->
                        new RuntimeException("Parking slot not found"));

        String slotStatus = slot.getSlotStatus();

        if (slotStatus == null
                || !slotStatus.equalsIgnoreCase("AVAILABLE")) {

            return false;
        }

        return !bookingRepository.existsOverlappingBooking(
                slotId,
                startTime,
                endTime,
                ACTIVE_STATUSES);
    }

    // Get booking history
    public List<Booking> getBookingHistory(Long userId) {

        return bookingRepository.findByUser_Id(userId);
    }

    // Search booking using reference
    public Booking getBookingByReference(String reference) {

        return bookingRepository.findByBookingReference(reference)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));
    }
}
