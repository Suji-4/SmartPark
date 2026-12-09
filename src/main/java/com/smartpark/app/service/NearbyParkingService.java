package com.smartpark.app.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.smartpark.app.dto.NearbyParkingResponse;
import com.smartpark.app.entity.ParkingLocation;
import com.smartpark.app.repository.ParkingLocationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NearbyParkingService {

    private final ParkingLocationRepository parkingLocationRepository;

    public List<NearbyParkingResponse> findNearbyParking(
            Double latitude, Double longitude) {

        return parkingLocationRepository.findByActiveTrue()
                .stream()
                .map(location -> new NearbyParkingResponse(
                        location.getId(),
                        location.getLocationName(),
                        location.getAddress(),
                        location.getLatitude(),
                        location.getLongitude(),
                        calculateDistance(
                                latitude,
                                longitude,
                                location.getLatitude(),
                                location.getLongitude()
                        )
                ))
                .sorted(Comparator.comparing(
                        NearbyParkingResponse::distanceInKm))
                .toList();
    }

    private double calculateDistance(
            double lat1, double lon1,
            double lat2, double lon2) {

        final int EARTH_RADIUS = 6371;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2)
                * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return Math.round(EARTH_RADIUS * c * 100.0) / 100.0;
    }
}