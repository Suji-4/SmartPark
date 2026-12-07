package com.smartpark.app.dto;

import java.time.LocalDateTime;

import com.smartpark.app.entity.SessionStatus;

public record ParkingSessionResponse(

        Long sessionId,
        Long bookingId,
        LocalDateTime entryTime,
        LocalDateTime exitTime,
        Long durationMinutes,
        SessionStatus sessionStatus

) {}
