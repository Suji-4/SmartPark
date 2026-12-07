
package com.smartpark.app.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.smartpark.app.entity.User;
import com.smartpark.app.entity.Vehicle;
import com.smartpark.app.repository.UserRepository;
import com.smartpark.app.repository.VehicleRepository;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public VehicleController(
            VehicleRepository vehicleRepository,
            UserRepository userRepository) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    // Add vehicle
    @PostMapping
    public Vehicle addVehicle(@RequestBody Vehicle vehicle) {

        if (vehicle.getUser() == null ||
                vehicle.getUser().getId() == null) {
            throw new RuntimeException("User ID is required");
        }

        Long userId = vehicle.getUser().getId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        vehicle.setUser(user);

        return vehicleRepository.save(vehicle);
    }

    // Get all vehicles
    @GetMapping
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    // Get vehicle by ID
    @GetMapping("/{id}")
    public Vehicle getVehicleById(@PathVariable Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));
    }
}
