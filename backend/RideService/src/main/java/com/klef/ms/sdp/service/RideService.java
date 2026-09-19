package com.klef.ms.sdp.service;

import java.util.List;

import com.klef.ms.sdp.dto.RideRequest;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.entity.RideStatus;

public interface RideService 
{
    RideResponse createRide(RideRequest request);

    RideResponse getRideById(Long id);

    List<RideResponse> getRidesByPassengerId(Long passengerId);

    List<RideResponse> getAllRides();

    RideResponse assignDriver(Long id, Long driverId);

    RideResponse updateRideStatus(Long id, RideStatus status);

    RideResponse cancelRide(Long id);

    RideResponse completeRide(Long id);
}
