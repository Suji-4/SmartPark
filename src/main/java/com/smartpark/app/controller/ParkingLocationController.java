
package com.smartpark.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.smartpark.app.dto.ParkingLocationRequest;
import com.smartpark.app.dto.ParkingLocationResponse;
import com.smartpark.app.service.ParkingLocationService;



@RestController
@RequestMapping("/api/locations")

public class ParkingLocationController {

    private final ParkingLocationService parkingLocationService;
    
    public ParkingLocationController(
            ParkingLocationService parkingLocationService) {
        this.parkingLocationService = parkingLocationService;
    }

    // Add Parking Location
    @PostMapping
    public ResponseEntity<ParkingLocationResponse> addLocation(
            @Valid @RequestBody ParkingLocationRequest request) {

        ParkingLocationResponse response =
                parkingLocationService.addLocation(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get All Parking Locations
    @GetMapping
    public ResponseEntity<List<ParkingLocationResponse>> getAllLocations() {

        List<ParkingLocationResponse> locations =
                parkingLocationService.getAllLocations();

        return ResponseEntity.ok(locations);
    }

    // Get Parking Location By ID
    @GetMapping("/{id}")
    public ResponseEntity<ParkingLocationResponse> getLocationById(
            @PathVariable Long id) {

        ParkingLocationResponse response =
                parkingLocationService.getLocationById(id);

        return ResponseEntity.ok(response);
    }

    // Update Parking Location
    @PutMapping("/{id}")
    public ResponseEntity<ParkingLocationResponse> updateLocation(
            @PathVariable Long id,
            @Valid @RequestBody ParkingLocationRequest request) {

        ParkingLocationResponse response =
                parkingLocationService.updateLocation(id, request);

        return ResponseEntity.ok(response);
    }

    // Deactivate Parking Location
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deactivateLocation(
            @PathVariable Long id) {

        String message =
                parkingLocationService.deactivateLocation(id);

        return ResponseEntity.ok(message);
    }
}