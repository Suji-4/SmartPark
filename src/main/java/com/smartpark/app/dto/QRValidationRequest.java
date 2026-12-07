package com.smartpark.app.dto;

import jakarta.validation.constraints.NotBlank;

public record QRValidationRequest(

        @NotBlank
        String qrToken

) {}
