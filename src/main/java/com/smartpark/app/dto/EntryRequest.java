package com.smartpark.app.dto;

import jakarta.validation.constraints.NotBlank;

public record EntryRequest(

        @NotBlank
        String qrToken

) {}
