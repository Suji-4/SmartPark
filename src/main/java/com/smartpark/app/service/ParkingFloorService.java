
package com.smartpark.app.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.smartpark.app.dto.ParkingFloorRequest;
import com.smartpark.app.dto.ParkingFloorResponse;
import com.smartpark.app.entity.ParkingFloor;
import com.smartpark.app.entity.ParkingLocation;
import com.smartpark.app.repository.ParkingFloorRepository;
import com.smartpark.app.repository.ParkingLocationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParkingFloorService {

    private final ParkingFloorRepository parkingFloorRepository;
    private final ParkingLocationRepository parkingLocationRepository;

    // Convert Entity to Response DTO
    private ParkingFloorResponse mapToResponse(ParkingFloor floor) {

        ParkingFloorResponse response = new ParkingFloorResponse();

        response.setId(floor.getId());
        response.setFloorName(floor.getFloorName());
        response.setParkingLocationId(
                floor.getParkingLocation().getId());
        response.setParkingLocationName(
                floor.getParkingLocation().getLocationName());

        return response;
    }

    // Add Parking Floor
    public ParkingFloorResponse addFloor(ParkingFloorRequest request) {

        ParkingLocation location = parkingLocationRepository
                .findById(request.getParkingLocationId())
                .orElseThrow(() -> new RuntimeException(
                        "Parking location not found with ID: "
                                + request.getParkingLocationId()));

        ParkingFloor floor = new ParkingFloor();

        floor.setFloorName(request.getFloorName());
        floor.setParkingLocation(location);

        ParkingFloor savedFloor = parkingFloorRepository.save(floor);

        return mapToResponse(savedFloor);
    }

    // Get All Parking Floors
    public List<ParkingFloorResponse> getAllFloors() {

        return parkingFloorRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Parking Floor By ID
    public ParkingFloorResponse getFloorById(Long id) {

        ParkingFloor floor = parkingFloorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Parking floor not found with ID: " + id));

        return mapToResponse(floor);
    }

    // Update Parking Floor
    public ParkingFloorResponse updateFloor(
            Long id, ParkingFloorRequest request) {

        ParkingFloor floor = parkingFloorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Parking floor not found with ID: " + id));

        ParkingLocation location = parkingLocationRepository
                .findById(request.getParkingLocationId())
                .orElseThrow(() -> new RuntimeException(
                        "Parking location not found with ID: "
                                + request.getParkingLocationId()));

        floor.setFloorName(request.getFloorName());
        floor.setParkingLocation(location);

        ParkingFloor updatedFloor = parkingFloorRepository.save(floor);

        return mapToResponse(updatedFloor);
    }

    // Delete Parking Floor
    public String deleteFloor(Long id) {

        ParkingFloor floor = parkingFloorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Parking floor not found with ID: " + id));

        parkingFloorRepository.delete(floor);

        return "Parking floor deleted successfully";
    }
}
