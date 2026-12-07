
package com.smartpark.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartpark.app.entity.ParkingFloor;

@Repository
public interface ParkingFloorRepository
        extends JpaRepository<ParkingFloor, Long> {

}
