
package com.smartpark.app.controller;

import com.smartpark.app.dto.VehicleRequest;
import com.smartpark.app.dto.VehicleResponse;
import com.smartpark.app.service.VehicleService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    public ResponseEntity<VehicleResponse> addVehicle(
            Authentication authentication,
            @Valid @RequestBody VehicleRequest request) {

        return ResponseEntity.ok(
                vehicleService.addVehicle(
                        authentication.getName(), request)
        );
    }

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getAllVehicles(
            Authentication authentication) {

        return ResponseEntity.ok(
                vehicleService.getAllVehicles(authentication.getName())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getVehicle(
            Authentication authentication,
            @PathVariable Long id) {

        return ResponseEntity.ok(
                vehicleService.getVehicle(authentication.getName(), id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequest request) {

        return ResponseEntity.ok(
                vehicleService.updateVehicle(
                        authentication.getName(), id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteVehicle(
            Authentication authentication,
            @PathVariable Long id) {

        vehicleService.deleteVehicle(authentication.getName(), id);

        return ResponseEntity.ok("Vehicle deleted successfully");
    }
}
