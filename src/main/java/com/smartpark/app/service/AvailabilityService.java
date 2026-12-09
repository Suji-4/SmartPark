package com.smartpark.app.service;

import com.smartpark.app.dto.AvailabilityRequest;

import com.smartpark.app.dto.AvailabilityResponse;
import com.smartpark.app.entity.BookingStatus;
import com.smartpark.app.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final BookingRepository bookingRepository;

    private static final List<BookingStatus> BLOCKING_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    public AvailabilityResponse checkAvailability(
            AvailabilityRequest request) {

        validateTime(request.startTime(), request.endTime());

        boolean overlapping =
                bookingRepository.hasOverlappingBooking(
                        request.parkingSlotId(),
                        request.startTime(),
                        request.endTime(),
                        BLOCKING_STATUSES
                );

        return new AvailabilityResponse(
                request.parkingSlotId(),
                !overlapping,
                request.startTime(),
                request.endTime(),
                overlapping
                        ? "Parking slot is not available"
                        : "Parking slot is available"
        );
    }

    public void validateTime(
            LocalDateTime startTime,
            LocalDateTime endTime) {

        if (startTime == null || endTime == null ||
                !startTime.isBefore(endTime)) {
            throw new IllegalArgumentException(
                    "Start time must be before end time");
        }

        if (!startTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Booking start time must be in the future");
        }
    }
}