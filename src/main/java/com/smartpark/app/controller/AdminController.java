package com.smartpark.app.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.smartpark.app.entity.*;
import com.smartpark.app.service.AdminService;

import lombok.RequiredArgsConstructor;
import com.smartpark.app.dto.VehicleResponse;
import com.smartpark.app.dto.UserProfileResponse;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // Get all users
    @GetMapping("/users")
    public List<UserProfileResponse> getAllUsers() {
        return adminService.getAllUsers();
    }

    // Get all vehicles
    @GetMapping("/vehicles")
    public List<VehicleResponse> getAllVehicles() {
        return adminService.getAllVehicles();
    }

    // Get all parking locations
    @GetMapping("/locations")
    public List<ParkingLocation> getAllLocations() {
        return adminService.getAllLocations();
    }

    // Get all parking slots
    @GetMapping("/slots")
    public List<ParkingSlot> getAllSlots() {
        return adminService.getAllSlots();
    }

    // Get all bookings
    @GetMapping("/bookings")
    public List<Booking> getAllBookings() {
        return adminService.getAllBookings();
    }

    // Get all payments
    @GetMapping("/payments")
    public List<Payment> getAllPayments() {
        return adminService.getAllPayments();
    }

    // Search bookings
    @GetMapping("/bookings/search")
    public List<Booking> searchBookings(
            @RequestParam String keyword) {

        return adminService.searchBookings(keyword);
    }
}