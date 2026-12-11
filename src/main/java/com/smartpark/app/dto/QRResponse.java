package com.smartpark.app.dto;

import java.time.LocalDateTime;

import com.smartpark.app.entity.QRStatus;

public record QRResponse(

        Long qrId,
        Long bookingId,
        String qrToken,
        QRStatus qrStatus,
        LocalDateTime generatedAt,
        LocalDateTime expiryTime,
        String qrImage

) {}
