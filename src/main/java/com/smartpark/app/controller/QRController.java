package com.smartpark.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartpark.app.dto.QRGenerateRequest;
import com.smartpark.app.dto.QRValidationRequest;

import com.smartpark.app.dto.QRResponse;
import com.smartpark.app.dto.QRValidationResponse;

import com.smartpark.app.service.QRService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/qr")
@CrossOrigin(origins = "*")
public class QRController {

    private final QRService qrService;

    public QRController(QRService qrService) {
        this.qrService = qrService;
    }

    // Generate QR code
    @PostMapping("/generate")
    public ResponseEntity<QRResponse> generateQR(
            @Valid @RequestBody QRGenerateRequest request) {

        return ResponseEntity.ok(
                qrService.generateQR(request.bookingId())
        );
    }

    // Validate QR code
    @PostMapping("/validate")
    public ResponseEntity<QRValidationResponse> validateQR(
            @Valid @RequestBody QRValidationRequest request) {

        return ResponseEntity.ok(
                qrService.validateQR(request.qrToken())
        );
    }
}
