
package com.smartpark.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartpark.app.entity.ParkingZone;

@Repository
public interface ParkingZoneRepository
        extends JpaRepository<ParkingZone, Long> {

}
