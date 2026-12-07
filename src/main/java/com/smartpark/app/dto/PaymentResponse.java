package com.smartpark.app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.smartpark.app.entity.PaymentStatus;

public record PaymentResponse(

        Long paymentId,
        Long bookingId,
        BigDecimal amount,
        String paymentMethod,
        PaymentStatus paymentStatus,
        String transactionReference,
        LocalDateTime paymentDate

) {}
