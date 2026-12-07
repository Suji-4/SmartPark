package com.smartpark.app.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartpark.app.dto.BookingRequest;
import com.smartpark.app.repository.BookingRepository;
import com.smartpark.app.repository.UserRepository;
import com.smartpark.app.repository.VehicleRepository;
import com.smartpark.app.repository.ParkingSlotRepository;

import com.smartpark.app.entity.Booking;
import com.smartpark.app.entity.BookingStatus;
import com.smartpark.app.entity.User;
import com.smartpark.app.entity.Vehicle;
import com.smartpark.app.entity.ParkingSlot;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingSlotRepository parkingSlotRepository;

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

    private final List<BookingStatus> activeStatuses =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    // Create a new booking
    @Transactional
    public Booking createBooking(BookingRequest request) {

        if (request.startTime() == null || request.endTime() == null) {
            throw new RuntimeException("Start time and end time are required");
        }

        if (!request.endTime().isAfter(request.startTime())) {
            throw new RuntimeException("End time must be after start time");
        }

        if (!request.startTime().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("Booking start time must be in the future");
        }

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        ParkingSlot slot = parkingSlotRepository.findById(request.parkingSlotId())
                .orElseThrow(() -> new RuntimeException("Parking slot not found"));

        if (!vehicle.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("This vehicle does not belong to this user");
        }

        if (Boolean.FALSE.equals(slot.getAvailable())) {
            throw new RuntimeException("Parking slot is unavailable");
        }

        boolean alreadyBooked = bookingRepository.existsOverlappingBooking(
                slot.getId(),
                request.startTime(),
                request.endTime(),
                activeStatuses
        );

        if (alreadyBooked) {
            throw new RuntimeException("Parking slot is already booked for this time");
        }

        Booking booking = new Booking();

        booking.setBookingReference(
                "SP-" + UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase()
        );

        booking.setUser(user);
        booking.setVehicle(vehicle);
        booking.setParkingSlot(slot);
        booking.setStartTime(request.startTime());
        booking.setEndTime(request.endTime());
        booking.setBookingStatus(BookingStatus.PENDING);

        BigDecimal amount = calculateFee(
                vehicle.getVehicleType(),
                request.startTime(),
                request.endTime()
        );

        booking.setTotalAmount(amount);

        return bookingRepository.save(booking);
    }

    // Calculate parking fee
    private BigDecimal calculateFee(
            String vehicleType,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        long minutes = Duration.between(startTime, endTime).toMinutes();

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
                .orElseThrow(() -> new RuntimeException("Booking not found"));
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
            throw new RuntimeException("Booking is already cancelled");
        }

        if (booking.getBookingStatus() != BookingStatus.PENDING
                && booking.getBookingStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("This booking cannot be cancelled");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);

        return bookingRepository.save(booking);
    }

    // Check slot availability
    public boolean checkAvailability(
            Long slotId,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        if (startTime == null || endTime == null
                || !endTime.isAfter(startTime)) {
            throw new RuntimeException("Invalid booking time");
        }

        parkingSlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Parking slot not found"));

        return !bookingRepository.existsOverlappingBooking(
                slotId,
                startTime,
                endTime,
                activeStatuses
        );
    }

    // Get booking history
    public List<Booking> getBookingHistory(Long userId) {

        return bookingRepository.findByUser_Id(userId);
    }

    // Search booking using reference
    public Booking getBookingByReference(String reference) {

        return bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }
}

