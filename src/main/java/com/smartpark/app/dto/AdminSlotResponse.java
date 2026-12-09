package com.smartpark.app.dto;

public record AdminSlotResponse(
        Long id,
        String slotNumber,
        String vehicleType,
        String slotStatus,
        Long parkingZoneId,
        String zoneName
) {}