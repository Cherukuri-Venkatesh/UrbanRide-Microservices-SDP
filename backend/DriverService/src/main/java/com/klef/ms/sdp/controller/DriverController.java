package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.DriverAvailabilityRequest;
import com.klef.ms.sdp.dto.DriverLocationRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.dto.VehicleRequest;
import com.klef.ms.sdp.dto.VehicleResponse;
import com.klef.ms.sdp.service.DriverService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @PostMapping
    public ResponseEntity<DriverResponse> createDriver(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId) {
        Long targetUserId = (userId != null) ? userId : headerUserId;
        DriverResponse response = driverService.createDriver(targetUserId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DriverResponse> getDriverById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(driverService.getDriverById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DriverResponse> updateDriver(
            @PathVariable("id") Long id,
            @RequestBody DriverResponse request) {
        return ResponseEntity.ok(driverService.updateDriver(id, request));
    }

    @PutMapping("/{id}/availability")
    public ResponseEntity<DriverResponse> updateAvailability(
            @PathVariable("id") Long id,
            @Valid @RequestBody DriverAvailabilityRequest request) {
        return ResponseEntity.ok(driverService.updateAvailability(id, request));
    }

    @PutMapping("/{id}/location")
    public ResponseEntity<DriverResponse> updateLocation(
            @PathVariable("id") Long id,
            @Valid @RequestBody DriverLocationRequest request) {
        return ResponseEntity.ok(driverService.updateLocation(id, request));
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<DriverResponse>> getNearbyDrivers(
            @RequestParam("lat") Double lat,
            @RequestParam("lon") Double lon,
            @RequestParam(value = "radius", required = false, defaultValue = "10.0") Double radius) {
        return ResponseEntity.ok(driverService.getNearbyDrivers(lat, lon, radius));
    }

    @PostMapping("/{id}/vehicles")
    public ResponseEntity<VehicleResponse> addVehicle(
            @PathVariable("id") Long id,
            @Valid @RequestBody VehicleRequest request) {
        VehicleResponse response = driverService.addVehicle(id, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}/vehicles")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByDriver(
            @PathVariable("id") Long id) {
        return ResponseEntity.ok(driverService.getVehiclesByDriver(id));
    }

    @GetMapping("/{id}/vehicles/{vehicleId}")
    public ResponseEntity<VehicleResponse> getVehicleById(
            @PathVariable("id") Long id,
            @PathVariable("vehicleId") Long vehicleId) {
        return ResponseEntity.ok(driverService.getVehicleById(id, vehicleId));
    }

    @PutMapping("/{id}/vehicles/{vehicleId}")
    public ResponseEntity<VehicleResponse> updateVehicle(
            @PathVariable("id") Long id,
            @PathVariable("vehicleId") Long vehicleId,
            @Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.ok(driverService.updateVehicle(id, vehicleId, request));
    }

    @PutMapping("/{id}/vehicles/{vehicleId}/activate")
    public ResponseEntity<VehicleResponse> activateVehicle(
            @PathVariable("id") Long id,
            @PathVariable("vehicleId") Long vehicleId) {
        return ResponseEntity.ok(driverService.activateVehicle(id, vehicleId));
    }

    @PutMapping("/{id}/vehicles/{vehicleId}/deactivate")
    public ResponseEntity<VehicleResponse> deactivateVehicle(
            @PathVariable("id") Long id,
            @PathVariable("vehicleId") Long vehicleId) {
        return ResponseEntity.ok(driverService.deactivateVehicle(id, vehicleId));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<DriverResponse> acceptRide(
            @PathVariable("id") Long id,
            @RequestParam(value = "rideId", required = false) Long rideId) {
        return ResponseEntity.ok(driverService.acceptRide(id, rideId));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<DriverResponse> rejectRide(
            @PathVariable("id") Long id,
            @RequestParam(value = "rideId", required = false) Long rideId) {
        return ResponseEntity.ok(driverService.rejectRide(id, rideId));
    }
}
