
package com.smartpark.app.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class ParkingZoneResponse {

    private Long id;

    private String zoneName;

    private Long parkingFloorId;

    private String parkingFloorName;
}
