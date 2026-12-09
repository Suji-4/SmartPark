
package com.smartpark.app.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.smartpark.app.dto.AdminUserResponse;
import com.smartpark.app.dto.AdminBookingResponse;
import com.smartpark.app.dto.AdminPaymentResponse;
import com.smartpark.app.dto.AdminVehicleResponse;
import com.smartpark.app.dto.AdminSlotResponse;
import com.smartpark.app.entity.*;
import com.smartpark.app.repository.*;

import lombok.RequiredArgsConstructor;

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
    public List<AdminUserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> new AdminUserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getPhoneNumber(),
                        user.getRole().getRoleName(),
                        user.isActive(),
                        user.getCreatedAt()
                ))
                .toList();
    }

 // Get all vehicles safely
    public List<AdminVehicleResponse> getAllVehicles() {

        return vehicleRepository.findAll()
                .stream()
                .map(vehicle -> new AdminVehicleResponse(
                        vehicle.getId(),
                        vehicle.getVehicleNumber(),
                        vehicle.getVehicleType(),
                        vehicle.getBrand(),
                        vehicle.getModel(),
                        vehicle.getUser().getId(),
                        vehicle.getUser().getName(),
                        vehicle.getUser().getEmail(),
                        vehicle.getCreatedAt()
                ))
                .toList();
    }
    // Get all parking locations
    public List<ParkingLocation> getAllLocations() {
        return parkingLocationRepository.findAll();
    }

 // Get all parking slots safely
    public List<AdminSlotResponse> getAllSlots() {

        return parkingSlotRepository.findAll()
                .stream()
                .map(slot -> new AdminSlotResponse(
                        slot.getId(),
                        slot.getSlotNumber(),
                        slot.getVehicleType(),
                        slot.getSlotStatus(),
                        slot.getParkingZone().getId(),
                        slot.getParkingZone().getZoneName()
                ))
                .toList();
    }

    // Get all bookings
    public List<AdminBookingResponse> getAllBookings() {

        return bookingRepository.findAll()
                .stream()
                .map(this::convertToBookingResponse)
                .toList();
    }

    // Convert Booking entity into safe DTO
    private AdminBookingResponse convertToBookingResponse(Booking booking) {

        User user = booking.getUser();
        Vehicle vehicle = booking.getVehicle();
        ParkingSlot slot = booking.getParkingSlot();

        return new AdminBookingResponse(
                booking.getId(),
                booking.getBookingReference(),
                user.getId(),
                user.getName(),
                user.getEmail(),
                vehicle.getVehicleNumber(),
                vehicle.getVehicleType(),
                slot.getId(),
                slot.getSlotNumber(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getBookingStatus() != null
                        ? booking.getBookingStatus().name()
                        : null,
                booking.getTotalAmount()
        );
    }
 // Get all payment records safely
    public List<AdminPaymentResponse> getAllPayments() {

        return paymentRepository.findAll()
                .stream()
                .map(payment -> new AdminPaymentResponse(
                        payment.getId(),
                        payment.getBooking().getId(),
                        payment.getBooking().getBookingReference(),
                        payment.getBooking().getUser().getName(),
                        payment.getBooking().getUser().getEmail(),
                        payment.getAmount(),
                        payment.getPaymentMethod(),
                        payment.getPaymentStatus(),
                        payment.getTransactionReference(),
                        payment.getPaymentDate()
                ))
                .toList();
    }

    // Search bookings
    public List<AdminBookingResponse> searchBookings(String keyword) {

        return bookingRepository.findAll()
                .stream()
                .filter(booking ->
                        booking.getBookingReference() != null
                        && booking.getBookingReference()
                                .toLowerCase()
                                .contains(keyword.toLowerCase()))
                .map(this::convertToBookingResponse)
                .toList();
    }
    
    
 // Update user active status
    public void updateUserStatus(Long id, Boolean active) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        user.setActive(active);

        userRepository.save(user);
    }
}
