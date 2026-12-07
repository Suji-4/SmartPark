
package com.smartpark.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class ParkingFloorRequest {

    @NotBlank(message = "Floor name is required")
    private String floorName;

    @NotNull(message = "Parking location ID is required")
    private Long parkingLocationId;
}
