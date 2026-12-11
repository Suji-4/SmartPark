
package com.smartpark.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartpark.app.entity.ParkingSession;

@Repository
public interface ParkingSessionRepository
        extends JpaRepository<ParkingSession, Long> {

    Optional<ParkingSession> findByBookingId(Long bookingId);

}
