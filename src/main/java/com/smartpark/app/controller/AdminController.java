package com.smartpark.app.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.smartpark.app.dto.AdminUserResponse;
import com.smartpark.app.dto.AdminBookingResponse;
import com.smartpark.app.entity.*;
import com.smartpark.app.service.AdminService;
import com.smartpark.app.dto.AdminPaymentResponse;
import com.smartpark.app.dto.UserStatusRequest;
import com.smartpark.app.dto.AdminVehicleResponse;
import com.smartpark.app.dto.AdminSlotResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public List<AdminUserResponse> getAllUsers() {
        return adminService.getAllUsers();
    }

    @GetMapping("/vehicles")
    public List<AdminVehicleResponse> getAllVehicles() {
        return adminService.getAllVehicles();
    }

    @GetMapping("/locations")
    public List<ParkingLocation> getAllLocations() {
        return adminService.getAllLocations();
    }

    @GetMapping("/slots")
    public List<AdminSlotResponse> getAllSlots() {
        return adminService.getAllSlots();
    }

    @GetMapping("/bookings")
    public List<AdminBookingResponse> getAllBookings() {
        return adminService.getAllBookings();
    }

    @GetMapping("/payments")
    public List<AdminPaymentResponse> getAllPayments() {
        return adminService.getAllPayments();
    }

    @GetMapping("/bookings/search")
    public List<AdminBookingResponse> searchBookings(
            @RequestParam String keyword) {

        return adminService.searchBookings(keyword);
    }
    
    @PutMapping("/users/{id}/status")
    public String updateUserStatus(
            @PathVariable Long id,
            @RequestBody UserStatusRequest request) {

        adminService.updateUserStatus(id, request.getActive());

        return "User status updated successfully";
    }
}