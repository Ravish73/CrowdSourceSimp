package com.cdac.dto;

import com.cdac.entities.CrowdLevel;
import com.cdac.entities.ParkingStatus;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LiveCrowdReportRequest {

    @NotNull(message = "Please select crowd level")
    private CrowdLevel crowdLevel;

    @NotNull(message = "Please select parking status")
    private ParkingStatus parkingStatus;

    @Min(value = 0, message = "Wait time cannot be negative")
    @Max(value = 300, message = "Wait time cannot exceed 300 minutes")
    private Integer waitTimeMinutes;

    @Size(max = 500, message = "Comment cannot exceed 500 characters")
    private String comment;

    private Double userLat;
    private Double userLng;
}
