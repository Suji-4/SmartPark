package com.smartpark.app.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "parking_slots")
@Data
public class ParkingSlot {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(nullable = false)
	    private String slotNumber;

	    @Column(nullable = false)
	    private String vehicleType;

	    @Column(nullable = false)
	    private String slotStatus;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "parking_zone_id", nullable = false)
	    private ParkingZone parkingZone;

}

