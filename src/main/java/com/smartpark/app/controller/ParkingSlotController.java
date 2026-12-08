
package com.smartpark.app.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.smartpark.app.service.ParkingSlotService;
import com.smartpark.app.dto.ParkingSlotResponse;
import com.smartpark.app.dto.ParkingSlotRequest;

@RestController
@RequestMapping("/api/slots")

public class ParkingSlotController {

	private final ParkingSlotService parkingSlotService;

	public ParkingSlotController(ParkingSlotService parkingSlotService) {
	    this.parkingSlotService = parkingSlotService;
	}
	
    @PostMapping
    public ResponseEntity<ParkingSlotResponse> addSlot(
            @Valid @RequestBody ParkingSlotRequest request) {

        ParkingSlotResponse response =
                parkingSlotService.addSlot(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ParkingSlotResponse>> getAllSlots() {

        List<ParkingSlotResponse> slots =
                parkingSlotService.getAllSlots();

        return ResponseEntity.ok(slots);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ParkingSlotResponse> getSlotById(
            @PathVariable Long id) {

        ParkingSlotResponse response =
                parkingSlotService.getSlotById(id);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ParkingSlotResponse> updateSlot(
            @PathVariable Long id,
            @Valid @RequestBody ParkingSlotRequest request) {

        ParkingSlotResponse response =
                parkingSlotService.updateSlot(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSlot(
            @PathVariable Long id) {

        String message = parkingSlotService.deleteSlot(id);

        return ResponseEntity.ok(message);
    }
}