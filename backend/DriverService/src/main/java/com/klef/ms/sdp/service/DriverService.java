package com.klef.ms.sdp.service;

import java.util.List;

import com.klef.ms.sdp.dto.DriverAvailabilityRequest;
import com.klef.ms.sdp.dto.DriverLocationRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.dto.VehicleRequest;
import com.klef.ms.sdp.dto.VehicleResponse;

public interface DriverService {

    // Driver operations
    DriverResponse createDriver(Long userId);

    DriverResponse getDriverById(Long userId);

    DriverResponse updateDriver(Long userId, DriverResponse request);

    DriverResponse updateAvailability(Long userId, DriverAvailabilityRequest request);

    DriverResponse updateLocation(Long userId, DriverLocationRequest request);

    List<DriverResponse> getNearbyDrivers(Double lat, Double lon, Double radius);

    // Vehicle operations
    VehicleResponse addVehicle(Long userId, VehicleRequest request);

    VehicleResponse getVehicleById(Long userId, Long vehicleId);

    List<VehicleResponse> getVehiclesByDriver(Long userId);

    VehicleResponse updateVehicle(Long userId, Long vehicleId, VehicleRequest request);

    VehicleResponse activateVehicle(Long userId, Long vehicleId);

    VehicleResponse deactivateVehicle(Long userId, Long vehicleId);

    // Driver ride actions
    DriverResponse acceptRide(Long userId, Long rideId);

    DriverResponse rejectRide(Long userId, Long rideId);
}
