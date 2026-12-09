package com.smartpark.app.dto;

import java.time.LocalDateTime;

public record AdminVehicleResponse(
        Long id,
        String vehicleNumber,
        String vehicleType,
        String brand,
        String model,
        Long userId,
        String userName,
        String userEmail,
        LocalDateTime createdAt
) {}