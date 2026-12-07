package com.smartpark.app.dto;

import jakarta.validation.constraints.NotNull;

public record QRGenerateRequest(

        @NotNull
        Long bookingId

) {}
