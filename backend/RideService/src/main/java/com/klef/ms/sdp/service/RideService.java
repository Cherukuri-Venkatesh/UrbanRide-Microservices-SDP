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

    List<RideResponse> getRidesByDriverId(Long driverId);

    List<RideResponse> getAllRides();

    List<RideResponse> getRidesByLocation(String pickup, String destination, String query);

    RideResponse updateRide(Long id, RideRequest request);

    void deleteRide(Long id);

    RideResponse assignDriver(Long id, Long driverId);

    RideResponse updateRideStatus(Long id, RideStatus status);

    RideResponse cancelRide(Long id);

    RideResponse completeRide(Long id);

    List<com.klef.ms.sdp.dto.DriverResponse> getNearbyDrivers(Double lat, Double lon, Double radius);
    com.klef.ms.sdp.dto.DriverResponse getDriverDetails(Long driverId);
    com.klef.ms.sdp.dto.UserResponse getPassengerDetails(Long passengerId);
}

