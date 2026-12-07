package com.smartpark.app.dto;

import java.time.LocalDateTime;

public record BookingRequest(
    Long userId,
    Long vehicleId,
    Long parkingSlotId,
    LocalDateTime startTime,
    LocalDateTime endTime
) {
}

