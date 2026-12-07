package com.smartpark.app.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartpark.app.dto.PaymentRequest;
import com.smartpark.app.dto.PaymentResponse;
import com.smartpark.app.dto.ReceiptResponse;

import com.smartpark.app.entity.Booking;
import com.smartpark.app.entity.BookingStatus;
import com.smartpark.app.entity.Payment;
import com.smartpark.app.entity.PaymentStatus;
import com.smartpark.app.entity.ParkingSession;

import com.smartpark.app.repository.BookingRepository;
import com.smartpark.app.repository.PaymentRepository;
import com.smartpark.app.repository.ParkingSessionRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final ParkingSessionRepository sessionRepository;
    private final FeeCalculationService feeCalculationService;

    public PaymentService(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            ParkingSessionRepository sessionRepository,
            FeeCalculationService feeCalculationService) {

        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.sessionRepository = sessionRepository;
        this.feeCalculationService = feeCalculationService;
    }

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {

        Booking booking = bookingRepository.findById(request.bookingId())
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new RuntimeException(
                    "Only pending bookings can be paid for"
            );
        }

        boolean alreadyPaid = paymentRepository
                .findFirstByBookingIdAndPaymentStatusOrderByPaymentDateDesc(
                        booking.getId(),
                        PaymentStatus.SUCCESS
                )
                .isPresent();

        if (alreadyPaid) {
            throw new RuntimeException(
                    "Payment has already been completed for this booking"
            );
        }

        // Use Member 3's saved booking amount when available.
        // Otherwise, calculate it using the vehicle rate.
        BigDecimal amount = booking.getTotalAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            amount = feeCalculationService.calculateFee(booking);
        }

        Payment payment = new Payment();

        payment.setBooking(booking);
        payment.setAmount(amount);
        payment.setPaymentMethod(request.paymentMethod());
        payment.setPaymentDate(LocalDateTime.now());

        // Create a unique transaction reference
        payment.setTransactionReference(
                "TXN-" + UUID.randomUUID()
        );

        if (Boolean.TRUE.equals(request.simulateSuccess())) {

            payment.setPaymentStatus(PaymentStatus.SUCCESS);

            // Confirm booking only after successful payment
            booking.setBookingStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);

        } else {

            payment.setPaymentStatus(PaymentStatus.FAILED);
        }

        Payment savedPayment = paymentRepository.save(payment);

        return convertToPaymentResponse(savedPayment);
    }

    public PaymentResponse getPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        return convertToPaymentResponse(payment);
    }

    public List<PaymentResponse> getPaymentsByBooking(Long bookingId) {

        List<Payment> payments =
                paymentRepository.findByBookingId(bookingId);

        return payments.stream()
                .map(this::convertToPaymentResponse)
                .toList();
    }

    public ReceiptResponse getReceipt(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        ParkingSession session = sessionRepository
                .findByBookingId(payment.getBooking().getId())
                .orElse(null);

        Long duration = null;
        LocalDateTime entryTime = null;
        LocalDateTime exitTime = null;

        if (session != null) {

            entryTime = session.getEntryTime();
            exitTime = session.getExitTime();

            if (entryTime != null && exitTime != null) {
                duration = java.time.Duration
                        .between(entryTime, exitTime)
                        .toMinutes();
            }
        }

        return new ReceiptResponse(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getBooking().getBookingReference(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus().toString(),
                payment.getTransactionReference(),
                payment.getPaymentDate(),
                entryTime,
                exitTime,
                duration
        );
    }

    private PaymentResponse convertToPaymentResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getTransactionReference(),
                payment.getPaymentDate()
        );
    }
}
