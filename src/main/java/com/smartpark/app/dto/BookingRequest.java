package com.smartpark.app.dto;


import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record BookingRequest(

        @NotNull
        Long vehicleId,

        @NotNull
        Long parkingSlotId,

        @NotNull
        @Future
        LocalDateTime startTime,

        @NotNull
        @Future
        LocalDateTime endTime

) {}