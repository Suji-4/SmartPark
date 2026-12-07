
package com.smartpark.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class ParkingZoneRequest {

    @NotBlank(message = "Zone name is required")
    private String zoneName;

    @NotNull(message = "Parking floor ID is required")
    private Long parkingFloorId;
}
