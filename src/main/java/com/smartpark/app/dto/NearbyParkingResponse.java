package com.smartpark.app.dto;

public record NearbyParkingResponse(
        Long id,
        String locationName,
        String address,
        Double latitude,
        Double longitude,
        Double distanceInKm
) {
}