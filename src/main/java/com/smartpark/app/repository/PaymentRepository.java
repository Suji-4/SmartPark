package com.smartpark.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartpark.app.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBookingId(Long bookingId);

    Optional<Payment> findFirstByBookingIdAndPaymentStatusOrderByPaymentDateDesc(
            Long bookingId,
            com.smartpark.app.entity.PaymentStatus paymentStatus
    );
}