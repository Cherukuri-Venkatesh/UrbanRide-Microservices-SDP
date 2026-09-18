package com.klef.ms.sdp.dto;

import com.klef.ms.sdp.entity.BookingStatus;
import com.klef.ms.sdp.entity.VehicleType;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponse {

    private Long id;
    private Long passengerId;
    private Long driverId;
    private Long rideId;
    private String pickupAddress;
    private String destinationAddress;
    private VehicleType vehicleType;
    private BookingStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
