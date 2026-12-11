package com.smartpark.app.dto;

public record QRValidationResponse(

        boolean valid,
        String message,
        Long bookingId

) {}
