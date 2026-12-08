package com.smartpark.app.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.smartpark.app.dto.*;
import com.smartpark.app.entity.*;
import com.smartpark.app.repository.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    // Generate booking report
    public List<BookingReportResponse> getBookingReports(
            LocalDate startDate, LocalDate endDate) {

        return bookingRepository.findAll()
                .stream()
                .filter(booking -> {

                    LocalDate bookingDate =
                            booking.getCreatedAt().toLocalDate();

                    return !bookingDate.isBefore(startDate)
                            && !bookingDate.isAfter(endDate);
                })
                .map(booking -> new BookingReportResponse(
                        booking.getId(),
                        booking.getBookingReference(),
                        booking.getUser().getId(),
                        booking.getUser().getName(),
                        booking.getVehicle().getId(),
                        booking.getParkingSlot().getId(),
                        booking.getParkingSlot().getSlotNumber(),
                        booking.getStartTime(),
                        booking.getEndTime(),
                        booking.getBookingStatus().name(),
                        booking.getTotalAmount(),
                        booking.getCreatedAt()
                ))
                .toList();
    }

    // Generate payment report
    public List<PaymentReportResponse> getPaymentReports(
            LocalDate startDate, LocalDate endDate) {

        return paymentRepository.findAll()
                .stream()
                .filter(payment -> {

                    if (payment.getPaymentDate() == null) {
                        return false;
                    }

                    LocalDate paymentDate =
                            payment.getPaymentDate().toLocalDate();

                    return !paymentDate.isBefore(startDate)
                            && !paymentDate.isAfter(endDate);
                })
                .map(payment -> new PaymentReportResponse(
                        payment.getId(),
                        payment.getBooking().getId(),
                        payment.getAmount(),
                        payment.getPaymentMethod(),
                        payment.getPaymentStatus().name(),
                        payment.getTransactionReference(),
                        payment.getPaymentDate()
                ))
                .toList();
    }

    // Booking statistics
    public BookingStatisticsResponse getBookingStatistics() {

        List<Booking> bookings = bookingRepository.findAll();

        long total = bookings.size();

        long confirmed = bookings.stream()
                .filter(b -> b.getBookingStatus().name()
                        .equals("CONFIRMED"))
                .count();

        long pending = bookings.stream()
                .filter(b -> b.getBookingStatus().name()
                        .equals("PENDING"))
                .count();

        long cancelled = bookings.stream()
                .filter(b -> b.getBookingStatus().name()
                        .equals("CANCELLED"))
                .count();

        return new BookingStatisticsResponse(
                total, confirmed, pending, cancelled
        );
    }

    // Payment statistics
    public PaymentStatisticsResponse getPaymentStatistics() {

        List<Payment> payments = paymentRepository.findAll();

        long total = payments.size();

        long successful = payments.stream()
                .filter(p -> p.getPaymentStatus().name()
                        .equals("SUCCESS")
                        || p.getPaymentStatus().name()
                        .equals("SUCCESSFUL"))
                .count();

        long failed = payments.stream()
                .filter(p -> p.getPaymentStatus().name()
                        .equals("FAILED"))
                .count();

        long pending = payments.stream()
                .filter(p -> p.getPaymentStatus().name()
                        .equals("PENDING"))
                .count();

        BigDecimal revenue = payments.stream()
                .filter(p -> p.getPaymentStatus().name()
                        .equals("SUCCESS")
                        || p.getPaymentStatus().name()
                        .equals("SUCCESSFUL"))
                .map(Payment::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new PaymentStatisticsResponse(
                total, successful, failed, pending, revenue
        );
    }
}