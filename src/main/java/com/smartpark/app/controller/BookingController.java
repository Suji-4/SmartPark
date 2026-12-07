package com.smartpark.app.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.smartpark.app.dto.BookingRequest;
import com.smartpark.app.entity.Booking;
import com.smartpark.app.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Create booking
    @PostMapping
    public Booking createBooking(@RequestBody BookingRequest request) {
        return bookingService.createBooking(request);
    }

    // Get bookings of a user
    @GetMapping("/my")
    public List<Booking> getMyBookings(@RequestParam Long userId) {
        return bookingService.getMyBookings(userId);
    }

    // Get booking by ID
    @GetMapping("/{id}")
    public Booking getBookingById(@PathVariable Long id) {
        return bookingService.getBookingById(id);
    }

    // Cancel booking
    @PutMapping("/{id}/cancel")
    public Booking cancelBooking(@PathVariable Long id) {
        return bookingService.cancelBooking(id);
    }

    // Check availability
    @GetMapping("/check-availability")
    public boolean checkAvailability(
            @RequestParam Long slotId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {

        return bookingService.checkAvailability(
                slotId, startTime, endTime);
    }

    // Get booking history
    @GetMapping("/history")
    public List<Booking> getBookingHistory(@RequestParam Long userId) {
        return bookingService.getBookingHistory(userId);
    }

    // Search booking by reference
    @GetMapping("/reference/{reference}")
    public Booking getBookingByReference(
            @PathVariable String reference) {
        return bookingService.getBookingByReference(reference);
    }
}

