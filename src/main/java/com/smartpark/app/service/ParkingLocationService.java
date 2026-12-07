
package com.smartpark.app.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.smartpark.app.dto.ParkingLocationRequest;
import com.smartpark.app.dto.ParkingLocationResponse;
import com.smartpark.app.entity.ParkingLocation;
import com.smartpark.app.repository.ParkingLocationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParkingLocationService {

    private final ParkingLocationRepository parkingLocationRepository;

    // Convert Entity to Response DTO
    private ParkingLocationResponse mapToResponse(ParkingLocation location) {

        ParkingLocationResponse response = new ParkingLocationResponse();

        response.setId(location.getId());
        response.setLocationName(location.getLocationName());
        response.setLocationType(location.getLocationType());
        response.setAddress(location.getAddress());
        response.setLatitude(location.getLatitude());
        response.setLongitude(location.getLongitude());
        response.setDescription(location.getDescription());
        response.setActive(location.getActive());

        return response;
    }

    // Add Parking Location
    public ParkingLocationResponse addLocation(ParkingLocationRequest request) {

        ParkingLocation location = new ParkingLocation();

        location.setLocationName(request.getLocationName());
        location.setLocationType(request.getLocationType());
        location.setAddress(request.getAddress());
        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        location.setDescription(request.getDescription());
        location.setActive(true);

        ParkingLocation savedLocation = parkingLocationRepository.save(location);

        return mapToResponse(savedLocation);
    }

    // Get All Parking Locations
    public List<ParkingLocationResponse> getAllLocations() {

        return parkingLocationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Parking Location By ID
    public ParkingLocationResponse getLocationById(Long id) {

        ParkingLocation location = parkingLocationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Parking location not found with ID: " + id));

        return mapToResponse(location);
    }

    // Update Parking Location
    public ParkingLocationResponse updateLocation(Long id, ParkingLocationRequest request) {

        ParkingLocation location = parkingLocationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Parking location not found with ID: " + id));

        location.setLocationName(request.getLocationName());
        location.setLocationType(request.getLocationType());
        location.setAddress(request.getAddress());
        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        location.setDescription(request.getDescription());

        ParkingLocation updatedLocation = parkingLocationRepository.save(location);

        return mapToResponse(updatedLocation);
    }

    // Deactivate Parking Location
    public String deactivateLocation(Long id) {

        ParkingLocation location = parkingLocationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Parking location not found with ID: " + id));

        location.setActive(false);

        parkingLocationRepository.save(location);

        return "Parking location deactivated successfully";
    }
}
