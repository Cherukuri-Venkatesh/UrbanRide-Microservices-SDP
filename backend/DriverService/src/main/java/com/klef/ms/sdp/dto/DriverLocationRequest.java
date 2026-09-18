package com.klef.ms.sdp.dto;

import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DriverLocationRequest 
{
    @NotNull
    private Double latitude;

    @NotNull
    private Double longitude;
}
