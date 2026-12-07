
package com.smartpark.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.smartpark.app.entity.ParkingSlot;

@Repository
public interface ParkingSlotRepository
        extends JpaRepository<ParkingSlot, Long> {
}
