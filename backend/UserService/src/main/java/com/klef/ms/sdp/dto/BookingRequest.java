package com.klef.ms.sdp.dto;

import com.klef.ms.sdp.entity.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookingRequest {

    @NotNull
    private Long passengerId;

    @NotBlank
    private String pickupAddress;

    @NotBlank
    private String destinationAddress;

    @NotNull
    private VehicleType vehicleType;
}
