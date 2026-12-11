package com.smartpark.app.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.smartpark.app.dto.*;
import com.smartpark.app.entity.*;
import com.smartpark.app.repository.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingLocationRepository parkingLocationRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public DashboardResponse getDashboard() {

        long totalUsers = userRepository.count();

        long totalVehicles = vehicleRepository.count();

        long totalLocations = parkingLocationRepository.count();

        List<ParkingSlot> slots = parkingSlotRepository.findAll();

        long totalSlots = slots.size();

        long availableSlots = slots.stream()
                .filter(slot -> "AVAILABLE".equalsIgnoreCase(slot.getSlotStatus()))
                .count();

        long occupiedSlots = slots.stream()
                .filter(slot -> "OCCUPIED".equalsIgnoreCase(slot.getSlotStatus()))
                .count();

        List<Booking> bookings = bookingRepository.findAll();

        long totalBookings = bookings.size();

        long confirmedBookings = bookings.stream()
                .filter(booking -> booking.getBookingStatus() != null
                        && booking.getBookingStatus().name().equals("CONFIRMED"))
                .count();

        long cancelledBookings = bookings.stream()
                .filter(booking -> booking.getBookingStatus() != null
                        && booking.getBookingStatus().name().equals("CANCELLED"))
                .count();

        BigDecimal totalRevenue = paymentRepository.findAll()
                .stream()
                .filter(payment -> payment.getPaymentStatus() != null
                        && payment.getPaymentStatus().name().equals("SUCCESS"))
                .map(Payment::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardResponse(
                totalUsers,
                totalVehicles,
                totalLocations,
                totalSlots,
                availableSlots,
                occupiedSlots,
                totalBookings,
                confirmedBookings,
                cancelledBookings,
                totalRevenue
        );
    }
}