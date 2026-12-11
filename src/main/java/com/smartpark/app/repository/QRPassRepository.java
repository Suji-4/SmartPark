package com.smartpark.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartpark.app.entity.QRPass;

public interface QRPassRepository extends JpaRepository<QRPass, Long> {

    Optional<QRPass> findByQrToken(String qrToken);

    Optional<QRPass> findByBookingId(Long bookingId);
}

