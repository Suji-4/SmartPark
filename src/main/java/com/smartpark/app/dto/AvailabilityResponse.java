package com.smartpark.app.dto;


import java.time.LocalDateTime;

public record AvailabilityResponse(
        Long parkingSlotId,
        boolean available,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String message
) {}