package com.smartpark.app.dto;

import java.time.LocalDateTime;

public record AdminUserResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String role,
        Boolean active,
        LocalDateTime createdAt
) {}