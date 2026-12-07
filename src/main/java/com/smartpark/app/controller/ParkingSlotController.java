
package com.smartpark.app.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.smartpark.app.entity.ParkingSlot;
import com.smartpark.app.repository.ParkingSlotRepository;

@RestController
@RequestMapping("/api/parking-slots")
public class ParkingSlotController {

    private final ParkingSlotRepository parkingSlotRepository;

    public ParkingSlotController(
            ParkingSlotRepository parkingSlotRepository) {
        this.parkingSlotRepository = parkingSlotRepository;
    }

    // Add parking slot
    @PostMapping
    public ParkingSlot addParkingSlot(@RequestBody ParkingSlot slot) {

        if (slot.getAvailable() == null) {
            slot.setAvailable(true);
        }

        return parkingSlotRepository.save(slot);
    }

    // Get all parking slots
    @GetMapping
    public List<ParkingSlot> getAllParkingSlots() {
        return parkingSlotRepository.findAll();
    }

    // Get parking slot by ID
    @GetMapping("/{id}")
    public ParkingSlot getParkingSlotById(@PathVariable Long id) {
        return parkingSlotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parking slot not found"));
    }
}
