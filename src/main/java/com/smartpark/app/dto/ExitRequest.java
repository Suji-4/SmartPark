package com.smartpark.app.dto;

import jakarta.validation.constraints.NotNull;

public record ExitRequest(

        @NotNull
        Long bookingId

) {}
