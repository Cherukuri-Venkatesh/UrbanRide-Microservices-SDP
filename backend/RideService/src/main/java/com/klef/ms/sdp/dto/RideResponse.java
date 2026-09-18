package com.klef.ms.sdp.dto;

import java.time.LocalDateTime;

import com.klef.ms.sdp.entity.RideStatus;
import com.klef.ms.sdp.entity.VehicleType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideResponse 
{
    private Long id;
    private Long passengerId;
    private Long driverId;
    private String pickupAddress;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private String destinationAddress;
    private Double destinationLatitude;
    private Double destinationLongitude;
    private Double distance;
    private Integer estimatedDuration;
    private Double estimatedFare;
    private Double finalFare;
    private VehicleType vehicleType;
    private RideStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
