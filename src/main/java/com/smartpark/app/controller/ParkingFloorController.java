
package com.smartpark.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.smartpark.app.dto.ParkingFloorRequest;
import com.smartpark.app.dto.ParkingFloorResponse;
import com.smartpark.app.service.ParkingFloorService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/floors")
@RequiredArgsConstructor
public class ParkingFloorController {

    private final ParkingFloorService parkingFloorService;

    // Create Parking Floor
    @PostMapping
    public ResponseEntity<ParkingFloorResponse> addFloor(
            @Valid @RequestBody ParkingFloorRequest request) {

        ParkingFloorResponse response =
                parkingFloorService.addFloor(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get All Parking Floors
    @GetMapping
    public ResponseEntity<List<ParkingFloorResponse>> getAllFloors() {

        List<ParkingFloorResponse> floors =
                parkingFloorService.getAllFloors();

        return ResponseEntity.ok(floors);
    }

    // Get Parking Floor By ID
    @GetMapping("/{id}")
    public ResponseEntity<ParkingFloorResponse> getFloorById(
            @PathVariable Long id) {

        ParkingFloorResponse response =
                parkingFloorService.getFloorById(id);

        return ResponseEntity.ok(response);
    }

    // Update Parking Floor
    @PutMapping("/{id}")
    public ResponseEntity<ParkingFloorResponse> updateFloor(
            @PathVariable Long id,
            @Valid @RequestBody ParkingFloorRequest request) {

        ParkingFloorResponse response =
                parkingFloorService.updateFloor(id, request);

        return ResponseEntity.ok(response);
    }

    // Delete Parking Floor
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFloor(
            @PathVariable Long id) {

        String message =
                parkingFloorService.deleteFloor(id);

        return ResponseEntity.ok(message);
    }
}
