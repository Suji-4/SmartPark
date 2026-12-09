package com.smartpark.app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.smartpark.app.entity.PaymentStatus;

public record AdminPaymentResponse(
        Long paymentId,
        Long bookingId,
        String bookingReference,
        String userName,
        String userEmail,
        BigDecimal amount,
        String paymentMethod,
        PaymentStatus paymentStatus,
        String transactionReference,
        LocalDateTime paymentDate
) {}