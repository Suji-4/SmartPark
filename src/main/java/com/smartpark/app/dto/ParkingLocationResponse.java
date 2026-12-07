
package com.smartpark.app.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class ParkingLocationResponse {

    private Long id;

    private String locationName;

    private String locationType;

    private String address;

    private Double latitude;

    private Double longitude;

    private String description;

    private Boolean active;
}
