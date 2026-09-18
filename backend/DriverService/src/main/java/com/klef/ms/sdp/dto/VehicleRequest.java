package com.klef.ms.sdp.dto;

import com.klef.ms.sdp.entity.VehicleType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VehicleRequest 
{
    @NotNull
    private VehicleType vehicleType;

    @NotBlank
    private String vehicleNumber;
}
