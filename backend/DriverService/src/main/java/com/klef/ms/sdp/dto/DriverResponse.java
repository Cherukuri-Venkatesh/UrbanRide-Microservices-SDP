package com.klef.ms.sdp.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DriverResponse 
{
    private Long userId;
    private Boolean available;
    private Double latitude;
    private Double longitude;
    private LocalDateTime lastLocationUpdate;
    private LocalDateTime updatedAt;
}
