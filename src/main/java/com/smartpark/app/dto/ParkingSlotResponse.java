
package com.smartpark.app.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class ParkingSlotResponse {

    private Long id;
    private String slotNumber;
    private String vehicleType;
    private String slotStatus;
    private Long parkingZoneId;
    private String parkingZoneName;
}
