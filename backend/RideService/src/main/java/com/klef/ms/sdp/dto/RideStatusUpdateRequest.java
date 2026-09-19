package com.klef.ms.sdp.dto;

import com.klef.ms.sdp.entity.RideStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideStatusUpdateRequest 
{
    @NotNull(message = "Status is required")
    private RideStatus status;
}
