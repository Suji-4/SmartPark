package com.smartpark.app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminBookingResponse(
        Long id,
        String bookingReference,
        Long userId,
        String userName,
        String userEmail,
        String vehicleNumber,
        String vehicleType,
        Long parkingSlotId,
        String slotNumber,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String bookingStatus,
        BigDecimal totalAmount
) {}