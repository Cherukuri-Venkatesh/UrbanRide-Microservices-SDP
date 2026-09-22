package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.DriverAvailabilityRequest;
import com.klef.ms.sdp.dto.DriverLocationRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.dto.VehicleRequest;
import com.klef.ms.sdp.dto.VehicleResponse;
import com.klef.ms.sdp.exception.ForbiddenException;
import com.klef.ms.sdp.exception.UnauthorizedException;
import com.klef.ms.sdp.security.AuthenticatedUser;
import com.klef.ms.sdp.service.DriverService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/api/drivers")
@CrossOrigin("*")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @PreAuthorize("hasRole('DRIVER')")
    @PostMapping
    public ResponseEntity<DriverResponse> createDriver(
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverCreationRole(authUser);
        DriverResponse response = driverService.createDriver(authUser.getUserId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<DriverResponse> getDriverById(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverOrAdminAccess(id, authUser);
        return ResponseEntity.ok(driverService.getDriverById(id));
    }

   
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<DriverResponse> updateDriver(
            @PathVariable("id") Long id,
            @RequestBody DriverResponse request,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverOrAdminAccess(id, authUser);
        return ResponseEntity.ok(driverService.updateDriver(id, request));
    }

    
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @PutMapping("/{id}/availability")
    public ResponseEntity<DriverResponse> updateAvailability(
            @PathVariable("id") Long id,
            @Valid @RequestBody DriverAvailabilityRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverOrAdminAccess(id, authUser);
        return ResponseEntity.ok(driverService.updateAvailability(id, request));
    }

   
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @PutMapping("/{id}/location")
    public ResponseEntity<DriverResponse> updateLocation(
            @PathVariable("id") Long id,
            @Valid @RequestBody DriverLocationRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverOrAdminAccess(id, authUser);
        return ResponseEntity.ok(driverService.updateLocation(id, request));
    }

   
    @PreAuthorize("hasAnyRole('ADMIN', 'DISPATCH', 'SERVICE')")
    @GetMapping("/nearby")
    public ResponseEntity<List<DriverResponse>> getNearbyDrivers(
            @RequestParam("lat") Double lat,
            @RequestParam("lon") Double lon,
            @RequestParam(value = "radius", required = false, defaultValue = "10.0") Double radius,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDispatchOrAdminAccess(authUser);
        return ResponseEntity.ok(driverService.getNearbyDrivers(lat, lon, radius));
    }

    
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @PostMapping("/{id}/vehicles")
    public ResponseEntity<VehicleResponse> addVehicle(
            @PathVariable("id") Long id,
            @Valid @RequestBody VehicleRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverOrAdminAccess(id, authUser);
        VehicleResponse response = driverService.addVehicle(id, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @GetMapping("/{id}/vehicles")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByDriver(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverOrAdminAccess(id, authUser);
        return ResponseEntity.ok(driverService.getVehiclesByDriver(id));
    }

   
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @GetMapping("/{id}/vehicles/{vehicleId}")
    public ResponseEntity<VehicleResponse> getVehicleById(
            @PathVariable("id") Long id,
            @PathVariable("vehicleId") Long vehicleId,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverOrAdminAccess(id, authUser);
        return ResponseEntity.ok(driverService.getVehicleById(id, vehicleId));
    }

    
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @PutMapping("/{id}/vehicles/{vehicleId}")
    public ResponseEntity<VehicleResponse> updateVehicle(
            @PathVariable("id") Long id,
            @PathVariable("vehicleId") Long vehicleId,
            @Valid @RequestBody VehicleRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverOrAdminAccess(id, authUser);
        return ResponseEntity.ok(driverService.updateVehicle(id, vehicleId, request));
    }

   
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @PutMapping("/{id}/vehicles/{vehicleId}/activate")
    public ResponseEntity<VehicleResponse> activateVehicle(
            @PathVariable("id") Long id,
            @PathVariable("vehicleId") Long vehicleId,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverOrAdminAccess(id, authUser);
        return ResponseEntity.ok(driverService.activateVehicle(id, vehicleId));
    }

    
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @PutMapping("/{id}/vehicles/{vehicleId}/deactivate")
    public ResponseEntity<VehicleResponse> deactivateVehicle(
            @PathVariable("id") Long id,
            @PathVariable("vehicleId") Long vehicleId,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverOrAdminAccess(id, authUser);
        return ResponseEntity.ok(driverService.deactivateVehicle(id, vehicleId));
    }

  
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @PutMapping("/{id}/accept")
    public ResponseEntity<DriverResponse> acceptRide(
            @PathVariable("id") Long id,
            @RequestParam(value = "rideId", required = false) Long rideId,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverOrAdminAccess(id, authUser);
        return ResponseEntity.ok(driverService.acceptRide(id, rideId));
    }

    
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @PutMapping("/{id}/reject")
    public ResponseEntity<DriverResponse> rejectRide(
            @PathVariable("id") Long id,
            @RequestParam(value = "rideId", required = false) Long rideId,
            @AuthenticationPrincipal AuthenticatedUser authUser) {
        validateDriverOrAdminAccess(id, authUser);
        return ResponseEntity.ok(driverService.rejectRide(id, rideId));
    }

    private void validateDriverCreationRole(AuthenticatedUser authUser) {
        if (authUser == null) {
            throw new UnauthorizedException("Full authentication is required to access this resource");
        }
        if (!"DRIVER".equalsIgnoreCase(authUser.getRole())) {
            throw new ForbiddenException("Access denied: Only users with DRIVER role can create a driver operational profile");
        }
    }

    private void validateDriverOrAdminAccess(Long targetId, AuthenticatedUser authUser) {
        if (authUser == null) {
            throw new UnauthorizedException("Full authentication is required to access this resource");
        }
        if ("ADMIN".equalsIgnoreCase(authUser.getRole())) {
            return;
        }
        if ("DRIVER".equalsIgnoreCase(authUser.getRole())) {
            if (!authUser.getUserId().equals(targetId)) {
                throw new ForbiddenException("Access denied: Drivers can only access their own operational resources");
            }
            return;
        }
        throw new ForbiddenException("Access denied: Role " + authUser.getRole() + " is not authorized for this operation");
    }

    private void validateDispatchOrAdminAccess(AuthenticatedUser authUser) {
        if (authUser == null) {
            throw new UnauthorizedException("Full authentication is required to access this resource");
        }
        if ("ADMIN".equalsIgnoreCase(authUser.getRole()) ||
            "SERVICE".equalsIgnoreCase(authUser.getRole()) ||
            "DISPATCH".equalsIgnoreCase(authUser.getRole())) {
            return;
        }
        throw new ForbiddenException("Access denied: Nearby driver lookup is reserved for dispatch services and administrators");
    }
}