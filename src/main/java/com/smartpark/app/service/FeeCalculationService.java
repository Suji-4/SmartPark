package com.smartpark.app.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.smartpark.app.entity.Booking;

@Service
public class FeeCalculationService {

    public BigDecimal calculateFee(Booking booking) {

        LocalDateTime startTime = booking.getStartTime();
        LocalDateTime endTime = booking.getEndTime();

        if (startTime == null || endTime == null ||
                !endTime.isAfter(startTime)) {
            throw new RuntimeException("Invalid booking time");
        }

        long minutes = Duration.between(startTime, endTime).toMinutes();

        // Round up partial hours
        long hours = (long) Math.ceil(minutes / 60.0);

        String vehicleType = String.valueOf(
                booking.getVehicle().getVehicleType()
        ).toUpperCase();

        BigDecimal hourlyRate;

        switch (vehicleType) {

            case "TWO_WHEELER":
                hourlyRate = BigDecimal.valueOf(20);
                break;

            case "CAR":
                hourlyRate = BigDecimal.valueOf(40);
                break;

            case "SUV":
                hourlyRate = BigDecimal.valueOf(60);
                break;

            default:
                throw new RuntimeException("Unsupported vehicle type");
        }

        return hourlyRate.multiply(BigDecimal.valueOf(hours));
    }
}
