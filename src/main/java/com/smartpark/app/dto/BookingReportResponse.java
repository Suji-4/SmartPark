package com.smartpark.app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingReportResponse {

    private Long bookingId;

    private String bookingReference;

    private Long userId;

    private String userName;

    private Long vehicleId;

    private Long parkingSlotId;

    private String slotNumber;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String bookingStatus;

    private BigDecimal totalAmount;

    private LocalDateTime createdAt;

}