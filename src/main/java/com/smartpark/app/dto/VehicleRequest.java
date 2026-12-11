
package com.smartpark.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@AllArgsConstructor
public class VehicleRequest {

    @NotBlank
    private String vehicleNumber;

    @NotBlank
    private String vehicleType;

    @NotBlank
    private String brand;

    private String model;

   
}
