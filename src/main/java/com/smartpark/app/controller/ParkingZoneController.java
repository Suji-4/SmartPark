
package com.smartpark.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.smartpark.app.dto.ParkingZoneRequest;
import com.smartpark.app.dto.ParkingZoneResponse;
import com.smartpark.app.service.ParkingZoneService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/zones")
@RequiredArgsConstructor
public class ParkingZoneController {

    private final ParkingZoneService parkingZoneService;

    // Create Parking Zone
    @PostMapping
    public ResponseEntity<ParkingZoneResponse> addZone(
            @Valid @RequestBody ParkingZoneRequest request) {

        ParkingZoneResponse response =
                parkingZoneService.addZone(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get All Parking Zones
    @GetMapping
    public ResponseEntity<List<ParkingZoneResponse>> getAllZones() {

        List<ParkingZoneResponse> zones =
                parkingZoneService.getAllZones();

        return ResponseEntity.ok(zones);
    }

    // Get Parking Zone By ID
    @GetMapping("/{id}")
    public ResponseEntity<ParkingZoneResponse> getZoneById(
            @PathVariable Long id) {

        ParkingZoneResponse response =
                parkingZoneService.getZoneById(id);

        return ResponseEntity.ok(response);
    }

    // Update Parking Zone
    @PutMapping("/{id}")
    public ResponseEntity<ParkingZoneResponse> updateZone(
            @PathVariable Long id,
            @Valid @RequestBody ParkingZoneRequest request) {

        ParkingZoneResponse response =
                parkingZoneService.updateZone(id, request);

        return ResponseEntity.ok(response);
    }

    // Delete Parking Zone
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteZone(
            @PathVariable Long id) {

        String message =
                parkingZoneService.deleteZone(id);

        return ResponseEntity.ok(message);
    }
}
