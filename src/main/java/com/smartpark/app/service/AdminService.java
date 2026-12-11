package com.smartpark.app.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.smartpark.app.entity.*;
import com.smartpark.app.repository.*;

import lombok.RequiredArgsConstructor;

import com.smartpark.app.dto.VehicleResponse;
import com.smartpark.app.dto.UserProfileResponse;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingLocationRepository parkingLocationRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    // Get all users
    public List<UserProfileResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> new UserProfileResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getPhoneNumber(),
                        user.getRole().getRoleName(),
                        user.isActive()
                ))
                .toList();
    }

    // Get all vehicles
    public List<VehicleResponse> getAllVehicles() {

        return vehicleRepository.findAll()
                .stream()
                .map(vehicle -> new VehicleResponse(
                        vehicle.getId(),
                        vehicle.getVehicleNumber(),
                        vehicle.getVehicleType(),
                        vehicle.getBrand(),
                        vehicle.getModel(),
                        vehicle.getCreatedAt()
                ))
                .toList();
    }
    // Get all parking locations
    public List<ParkingLocation> getAllLocations() {
        return parkingLocationRepository.findAll();
    }

    // Get all parking slots
    public List<ParkingSlot> getAllSlots() {
        return parkingSlotRepository.findAll();
    }

    // Get all bookings
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // Get all payment records
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Search booking using booking reference
    public List<Booking> searchBookings(String keyword) {

        return bookingRepository.findAll()
                .stream()
                .filter(booking ->
                    booking.getBookingReference()
                    .toLowerCase()
                    .contains(keyword.toLowerCase()))
                .toList();
    }
}