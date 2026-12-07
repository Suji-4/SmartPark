package com.smartpark.app.service;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartpark.app.dto.ParkingSessionResponse;

import com.smartpark.app.entity.Booking;
import com.smartpark.app.entity.BookingStatus;
import com.smartpark.app.entity.ParkingSession;
import com.smartpark.app.entity.QRPass;
import com.smartpark.app.entity.SessionStatus;

import com.smartpark.app.repository.BookingRepository;
import com.smartpark.app.repository.ParkingSessionRepository;

@Service
public class ParkingSessionService {

    private final ParkingSessionRepository sessionRepository;
    private final BookingRepository bookingRepository;
    private final QRService qrService;

    public ParkingSessionService(
            ParkingSessionRepository sessionRepository,
            BookingRepository bookingRepository,
            QRService qrService) {

        this.sessionRepository = sessionRepository;
        this.bookingRepository = bookingRepository;
        this.qrService = qrService;
    }

    @Transactional
    public ParkingSessionResponse recordEntry(String qrToken) {

        var validation = qrService.validateQR(qrToken);

        if (!validation.valid()) {
            throw new RuntimeException(validation.message());
        }

        Long bookingId = validation.bookingId();

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if (booking.getBookingStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException(
                    "Booking is not confirmed"
            );
        }

        if (sessionRepository.findByBookingId(bookingId).isPresent()) {
            throw new RuntimeException(
                    "A parking session already exists for this booking"
            );
        }

        QRPass qrPass = qrService.getQRByToken(qrToken);

        ParkingSession session = new ParkingSession();

        session.setBooking(booking);
        session.setEntryTime(LocalDateTime.now());
        session.setExitTime(null);
        session.setSessionStatus(SessionStatus.ACTIVE);

        ParkingSession savedSession =
                sessionRepository.save(session);

        qrService.markQRAsUsed(qrPass);

        return convertToResponse(savedSession);
    }

    @Transactional
    public ParkingSessionResponse recordExit(Long bookingId) {

        ParkingSession session = sessionRepository
                .findByBookingId(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Parking session not found"));

        if (session.getSessionStatus() == SessionStatus.COMPLETED) {
            throw new RuntimeException(
                    "Vehicle exit has already been recorded"
            );
        }

        session.setExitTime(LocalDateTime.now());
        session.setSessionStatus(SessionStatus.COMPLETED);

        Booking booking = session.getBooking();

        booking.setBookingStatus(BookingStatus.COMPLETED);
        bookingRepository.save(booking);

        ParkingSession savedSession =
                sessionRepository.save(session);

        return convertToResponse(savedSession);
    }

    public ParkingSessionResponse getSession(Long bookingId) {

        ParkingSession session = sessionRepository
                .findByBookingId(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Parking session not found"));

        return convertToResponse(session);
    }

    private ParkingSessionResponse convertToResponse(
            ParkingSession session) {

        Long duration = null;

        if (session.getEntryTime() != null &&
                session.getExitTime() != null) {

            duration = Duration.between(
                    session.getEntryTime(),
                    session.getExitTime()
            ).toMinutes();
        }

        return new ParkingSessionResponse(
                session.getId(),
                session.getBooking().getId(),
                session.getEntryTime(),
                session.getExitTime(),
                duration,
                session.getSessionStatus()
        );
    }
}
