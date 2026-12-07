
package com.smartpark.app.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class ParkingFloorResponse {

    private Long id;

    private String floorName;

    private Long parkingLocationId;

    private String parkingLocationName;
}
