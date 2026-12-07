
package com.smartpark.app.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.smartpark.app.dto.ParkingZoneRequest;
import com.smartpark.app.dto.ParkingZoneResponse;
import com.smartpark.app.entity.ParkingFloor;
import com.smartpark.app.entity.ParkingZone;
import com.smartpark.app.repository.ParkingFloorRepository;
import com.smartpark.app.repository.ParkingZoneRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParkingZoneService {

    private final ParkingZoneRepository parkingZoneRepository;
    private final ParkingFloorRepository parkingFloorRepository;

    // Convert Entity to Response DTO
    private ParkingZoneResponse mapToResponse(ParkingZone zone) {

        ParkingZoneResponse response = new ParkingZoneResponse();

        response.setId(zone.getId());
        response.setZoneName(zone.getZoneName());
        response.setParkingFloorId(zone.getParkingFloor().getId());
        response.setParkingFloorName(
                zone.getParkingFloor().getFloorName());

        return response;
    }

    // Add Parking Zone
    public ParkingZoneResponse addZone(ParkingZoneRequest request) {

        ParkingFloor floor = parkingFloorRepository
                .findById(request.getParkingFloorId())
                .orElseThrow(() -> new RuntimeException(
                        "Parking floor not found with ID: "
                                + request.getParkingFloorId()));

        ParkingZone zone = new ParkingZone();

        zone.setZoneName(request.getZoneName());
        zone.setParkingFloor(floor);

        ParkingZone savedZone = parkingZoneRepository.save(zone);

        return mapToResponse(savedZone);
    }

    // Get All Parking Zones
    public List<ParkingZoneResponse> getAllZones() {

        return parkingZoneRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Parking Zone By ID
    public ParkingZoneResponse getZoneById(Long id) {

        ParkingZone zone = parkingZoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Parking zone not found with ID: " + id));

        return mapToResponse(zone);
    }

    // Update Parking Zone
    public ParkingZoneResponse updateZone(
            Long id, ParkingZoneRequest request) {

        ParkingZone zone = parkingZoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Parking zone not found with ID: " + id));

        ParkingFloor floor = parkingFloorRepository
                .findById(request.getParkingFloorId())
                .orElseThrow(() -> new RuntimeException(
                        "Parking floor not found with ID: "
                                + request.getParkingFloorId()));

        zone.setZoneName(request.getZoneName());
        zone.setParkingFloor(floor);

        ParkingZone updatedZone = parkingZoneRepository.save(zone);

        return mapToResponse(updatedZone);
    }

    // Delete Parking Zone
    public String deleteZone(Long id) {

        ParkingZone zone = parkingZoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Parking zone not found with ID: " + id));

        parkingZoneRepository.delete(zone);

        return "Parking zone deleted successfully";
    }
}
