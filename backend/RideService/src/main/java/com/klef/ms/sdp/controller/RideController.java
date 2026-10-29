package com.klef.ms.sdp.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.RideRequest;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.dto.RideStatusUpdateRequest;
import com.klef.ms.sdp.service.RideService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/ride")
@CrossOrigin("*")
public class RideController {

    @Autowired
    private RideService service;

    @GetMapping("/")
    public String home() {
        return "Ride Service Project";
    }

    @PostMapping("/add")
    public ResponseEntity<RideResponse> createRide(@Valid @RequestBody RideRequest request) {
        return new ResponseEntity<>(service.createRide(request), HttpStatus.CREATED);
    }

    @GetMapping("/displayall")
    public ResponseEntity<List<RideResponse>> getAllRides() {
        return ResponseEntity.ok(service.getAllRides());
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<RideResponse> getRideById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.getRideById(id));
    }

    @GetMapping("/displaybypassenger/{passengerId}")
    public ResponseEntity<List<RideResponse>> getRidesByPassengerId(@PathVariable("passengerId") Long passengerId) {
        return ResponseEntity.ok(service.getRidesByPassengerId(passengerId));
    }

    @GetMapping("/displaybydriver/{driverId}")
    public ResponseEntity<List<RideResponse>> getRidesByDriverId(@PathVariable("driverId") Long driverId) {
        return ResponseEntity.ok(service.getRidesByDriverId(driverId));
    }

    @GetMapping("/displaybyaddress")
    public ResponseEntity<List<RideResponse>> getRidesByLocation(
            @RequestParam(value = "pickup", required = false) String pickup,
            @RequestParam(value = "destination", required = false) String destination,
            @RequestParam(value = "query", required = false) String query) {
        return ResponseEntity.ok(service.getRidesByLocation(pickup, destination, query));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<RideResponse> updateRide(
            @PathVariable("id") Long id,
            @Valid @RequestBody RideRequest request) {
        return ResponseEntity.ok(service.updateRide(id, request));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, String>> deleteRide(@PathVariable("id") Long id) {
        service.deleteRide(id);
        return ResponseEntity.ok(Map.of("message", "Ride deleted successfully."));
    }

    @PutMapping("/assigndriver/{id}")
    public ResponseEntity<RideResponse> assignDriver(
            @PathVariable("id") Long id,
            @RequestParam(required = false) Long driverId,
            @RequestBody(required = false) Map<String, Object> body) {
        Long resolvedDriverId = driverId;
        if (resolvedDriverId == null && body != null && body.containsKey("driverId")) {
            resolvedDriverId = Long.valueOf(body.get("driverId").toString());
        }
        if (resolvedDriverId == null) {
            throw new IllegalArgumentException("Driver ID is required");
        }
        return ResponseEntity.ok(service.assignDriver(id, resolvedDriverId));
    }

    @PutMapping("/updatestatus/{id}")
    public ResponseEntity<RideResponse> updateRideStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody RideStatusUpdateRequest request) {
        return ResponseEntity.ok(service.updateRideStatus(id, request.getStatus()));
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<RideResponse> cancelRide(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.cancelRide(id));
    }

    @PutMapping("/complete/{id}")
    public ResponseEntity<RideResponse> completeRide(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.completeRide(id));
    }

    @GetMapping("/nearbydrivers")
    public ResponseEntity<List<com.klef.ms.sdp.dto.DriverResponse>> getNearbyDrivers(
            @RequestParam("lat") Double lat,
            @RequestParam("lon") Double lon,
            @RequestParam(value = "radius", required = false, defaultValue = "10.0") Double radius) {
        return ResponseEntity.ok(service.getNearbyDrivers(lat, lon, radius));
    }

    @GetMapping("/driverdetails/{driverId}")
    public ResponseEntity<com.klef.ms.sdp.dto.DriverResponse> getDriverDetails(@PathVariable("driverId") Long driverId) {
        return ResponseEntity.ok(service.getDriverDetails(driverId));
    }

    @GetMapping("/passengerdetails/{passengerId}")
    public ResponseEntity<com.klef.ms.sdp.dto.UserResponse> getPassengerDetails(@PathVariable("passengerId") Long passengerId) {
        return ResponseEntity.ok(service.getPassengerDetails(passengerId));
    }
}
