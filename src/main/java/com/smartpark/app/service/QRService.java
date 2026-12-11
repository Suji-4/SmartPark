package com.smartpark.app.service;


import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import com.smartpark.app.dto.QRResponse;
import com.smartpark.app.dto.QRValidationResponse;

import com.smartpark.app.entity.Booking;
import com.smartpark.app.entity.BookingStatus;
import com.smartpark.app.entity.PaymentStatus;
import com.smartpark.app.entity.QRPass;
import com.smartpark.app.entity.QRStatus;

import com.smartpark.app.repository.BookingRepository;
import com.smartpark.app.repository.PaymentRepository;
import com.smartpark.app.repository.QRPassRepository;

@Service
public class QRService {

    private final QRPassRepository qrRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public QRService(
            QRPassRepository qrRepository,
            BookingRepository bookingRepository,
            PaymentRepository paymentRepository) {

        this.qrRepository = qrRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public QRResponse generateQR(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if (booking.getBookingStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException(
                    "QR can only be generated for confirmed bookings"
            );
        }

        boolean paymentSuccess = paymentRepository
                .findFirstByBookingIdAndPaymentStatusOrderByPaymentDateDesc(
                        bookingId,
                        PaymentStatus.SUCCESS
                )
                .isPresent();

        if (!paymentSuccess) {
            throw new RuntimeException(
                    "Successful payment is required to generate QR"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        // QR expires two hours after the booking's end time.
        LocalDateTime expiry = booking.getEndTime().plusHours(2);

        if (!expiry.isAfter(now)) {
            throw new RuntimeException(
                    "Booking has already expired"
            );
        }

        QRPass qrPass = qrRepository.findByBookingId(bookingId)
                .orElse(new QRPass());

        if (qrPass.getQrStatus() == QRStatus.USED) {
            throw new RuntimeException(
                    "This booking's QR code has already been used"
            );
        }

        qrPass.setBooking(booking);
        qrPass.setQrToken(UUID.randomUUID().toString());
        qrPass.setQrStatus(QRStatus.ACTIVE);
        qrPass.setGeneratedAt(now);
        qrPass.setExpiryTime(expiry);

        QRPass savedQR = qrRepository.save(qrPass);

        String qrImage = generateQRCodeImage(savedQR.getQrToken());

        return new QRResponse(
                savedQR.getId(),
                bookingId,
                savedQR.getQrToken(),
                savedQR.getQrStatus(),
                savedQR.getGeneratedAt(),
                savedQR.getExpiryTime(),
                qrImage
        );
    }

    public QRValidationResponse validateQR(String token) {

        QRPass qrPass = qrRepository.findByQrToken(token)
                .orElse(null);

        if (qrPass == null) {
            return new QRValidationResponse(
                    false,
                    "Invalid QR code",
                    null
            );
        }

        if (qrPass.getQrStatus() == QRStatus.USED) {
            return new QRValidationResponse(
                    false,
                    "QR code has already been used",
                    qrPass.getBooking().getId()
            );
        }

        if (qrPass.getQrStatus() == QRStatus.CANCELLED) {
            return new QRValidationResponse(
                    false,
                    "QR code has been cancelled",
                    qrPass.getBooking().getId()
            );
        }

        if (qrPass.getExpiryTime().isBefore(LocalDateTime.now())) {

            qrPass.setQrStatus(QRStatus.EXPIRED);
            qrRepository.save(qrPass);

            return new QRValidationResponse(
                    false,
                    "QR code has expired",
                    qrPass.getBooking().getId()
            );
        }

        if (qrPass.getQrStatus() != QRStatus.ACTIVE) {
            return new QRValidationResponse(
                    false,
                    "QR code is not active",
                    qrPass.getBooking().getId()
            );
        }

        return new QRValidationResponse(
                true,
                "QR code is valid",
                qrPass.getBooking().getId()
        );
    }

    public QRPass getQRByToken(String token) {

        return qrRepository.findByQrToken(token)
                .orElseThrow(() ->
                        new RuntimeException("QR code not found"));
    }

    @Transactional
    public void markQRAsUsed(QRPass qrPass) {

        qrPass.setQrStatus(QRStatus.USED);
        qrRepository.save(qrPass);
    }

    private String generateQRCodeImage(String token) {

        try {

            QRCodeWriter writer = new QRCodeWriter();

            BitMatrix matrix = writer.encode(
                    token,
                    BarcodeFormat.QR_CODE,
                    300,
                    300
            );

            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            MatrixToImageWriter.writeToStream(
                    matrix,
                    "PNG",
                    outputStream
            );

            return Base64.getEncoder().encodeToString(
                    outputStream.toByteArray()
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate QR image",
                    e
            );
        }
    }
}
