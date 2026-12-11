package com.smartpark.app.dto;


import com.smartpark.app.entity.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        String bookingReference,
        Long vehicleId,
        Long parkingSlotId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BookingStatus bookingStatus,
        BigDecimal totalAmount
) {}