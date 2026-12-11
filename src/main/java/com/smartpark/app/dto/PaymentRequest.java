package com.smartpark.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(

        @NotNull
        Long bookingId,

        @NotBlank
        String paymentMethod,

        @NotNull
        Boolean simulateSuccess

) {}
