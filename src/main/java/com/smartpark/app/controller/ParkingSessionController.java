package com.smartpark.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartpark.app.dto.EntryRequest;
import com.smartpark.app.dto.ExitRequest;

import com.smartpark.app.dto.ParkingSessionResponse;

import com.smartpark.app.service.ParkingSessionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/sessions")
@CrossOrigin(origins = "*")
public class ParkingSessionController {

    private final ParkingSessionService sessionService;

    public ParkingSessionController(
            ParkingSessionService sessionService) {

        this.sessionService = sessionService;
    }

    // Record vehicle entry using QR token
    @PostMapping("/entry")
    public ResponseEntity<ParkingSessionResponse> recordEntry(
            @Valid @RequestBody EntryRequest request) {

        return ResponseEntity.ok(
                sessionService.recordEntry(request.qrToken())
        );
    }

    // Record vehicle exit
    @PostMapping("/exit")
    public ResponseEntity<ParkingSessionResponse> recordExit(
            @Valid @RequestBody ExitRequest request) {

        return ResponseEntity.ok(
                sessionService.recordExit(request.bookingId())
        );
    }

    // View parking session
    @GetMapping("/{bookingId}")
    public ResponseEntity<ParkingSessionResponse> getSession(
            @PathVariable Long bookingId) {

        return ResponseEntity.ok(
                sessionService.getSession(bookingId)
        );
    }
}
