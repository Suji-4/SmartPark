package com.smartpark.app.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.smartpark.app.dto.NearbyParkingResponse;
import com.smartpark.app.service.NearbyParkingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/nearby-parking")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class NearbyParkingController {

    private final NearbyParkingService nearbyParkingService;

    @GetMapping
    public List<NearbyParkingResponse> getNearbyParking(
            @RequestParam Double latitude,
            @RequestParam Double longitude) {

        return nearbyParkingService.findNearbyParking(latitude, longitude);
    }
}