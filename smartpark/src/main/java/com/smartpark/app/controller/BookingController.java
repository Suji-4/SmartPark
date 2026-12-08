package com.smartpark.app.controller;


import com.smartpark.app.dto.*;
import com.smartpark.app.service.AvailabilityService;
import com.smartpark.app.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final AvailabilityService availabilityService;

    @PostMapping
    public BookingResponse createBooking(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication) {

        return bookingService.createBooking(
                request, authentication.getName());
    }

    @GetMapping("book")
    public List<BookingResponse> getMyBookings(
            Authentication authentication) {

        return bookingService.getMyBookings(
                authentication.getName());
    }

    @GetMapping("/{id}")
    public BookingResponse getBooking(
            @PathVariable Long id,
            Authentication authentication) {

        return bookingService.getBooking(
                id, authentication.getName());
    }

    @PutMapping("/{id}/cancel")
    public BookingResponse cancelBooking(
            @PathVariable Long id,
            Authentication authentication) {

        return bookingService.cancelBooking(
                id, authentication.getName());
    }

    @GetMapping("/check-availability")
    public AvailabilityResponse checkAvailability(
            @Valid @ModelAttribute AvailabilityRequest request) {

        return availabilityService.checkAvailability(request);
    }

    @GetMapping("/history")
    public List<BookingHistoryResponse> getHistory(
            Authentication authentication) {

        return bookingService.getBookingHistory(
                authentication.getName());
    }

    @GetMapping("/reference/{reference}")
    public BookingResponse getByReference(
            @PathVariable String reference,
            Authentication authentication) {

        return bookingService.getByReference(
                reference, authentication.getName());
    }
}