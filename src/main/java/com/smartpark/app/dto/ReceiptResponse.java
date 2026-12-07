package com.smartpark.app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReceiptResponse(

        Long paymentId,
        Long bookingId,
        String bookingReference,
        BigDecimal amount,
        String paymentMethod,
        String paymentStatus,
        String transactionReference,
        LocalDateTime paymentDate,
        LocalDateTime entryTime,
        LocalDateTime exitTime,
        Long durationMinutes

) {}
