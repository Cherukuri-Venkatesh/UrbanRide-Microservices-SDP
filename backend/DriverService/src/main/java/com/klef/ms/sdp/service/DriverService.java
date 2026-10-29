package com.klef.ms.sdp.service;

import java.util.List;

import com.klef.ms.sdp.dto.DriverAvailabilityRequest;
import com.klef.ms.sdp.dto.DriverLocationRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.dto.VehicleRequest;
import com.klef.ms.sdp.dto.VehicleResponse;

public interface DriverService {

    DriverResponse createDriver(Long userId);

    List<DriverResponse> getAllDrivers();

    DriverResponse getDriverById(Long userId);

    DriverResponse updateDriver(Long userId, DriverResponse request);

    void deleteDriver(Long userId);

    DriverResponse updateAvailability(Long userId, DriverAvailabilityRequest request);

    DriverResponse updateLocation(Long userId, DriverLocationRequest request);

    List<DriverResponse> getNearbyDrivers(Double lat, Double lon, Double radius);

    VehicleResponse addVehicle(Long userId, VehicleRequest request);

    VehicleResponse getVehicleById(Long userId, Long vehicleId);

    List<VehicleResponse> getVehiclesByDriver(Long userId);

    VehicleResponse updateVehicle(Long userId, Long vehicleId, VehicleRequest request);

    void deleteVehicle(Long userId, Long vehicleId);

    VehicleResponse activateVehicle(Long userId, Long vehicleId);

    VehicleResponse deactivateVehicle(Long userId, Long vehicleId);

    DriverResponse acceptRide(Long userId, Long rideId);

    DriverResponse rejectRide(Long userId, Long rideId);

    List<com.klef.ms.sdp.dto.RideResponse> getDriverRides(Long driverId);
}

