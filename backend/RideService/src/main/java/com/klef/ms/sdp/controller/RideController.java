package com.klef.ms.sdp.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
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
public class RideController 
{
    @Autowired
    private RideService service;

    @PostMapping
    public ResponseEntity<RideResponse> createRide(@Valid @RequestBody RideRequest request) 
    {
        return new ResponseEntity<>(service.createRide(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RideResponse> getRideById(@PathVariable Long id) 
    {
        return ResponseEntity.ok(service.getRideById(id));
    }

    @GetMapping("/passenger/{passengerId}")
    public ResponseEntity<List<RideResponse>> getRidesByPassengerId(@PathVariable Long passengerId) 
    {
        return ResponseEntity.ok(service.getRidesByPassengerId(passengerId));
    }

    @GetMapping
    public ResponseEntity<List<RideResponse>> getAllRides() 
    {
        return ResponseEntity.ok(service.getAllRides());
    }

    @PutMapping("/{id}/driver")
    public ResponseEntity<RideResponse> assignDriver(
            @PathVariable Long id,
            @RequestParam(required = false) Long driverId,
            @RequestBody(required = false) Map<String, Object> body) 
    {
        Long resolvedDriverId = driverId;
        if (resolvedDriverId == null && body != null && body.containsKey("driverId")) 
        {
            resolvedDriverId = Long.valueOf(body.get("driverId").toString());
        }
        if (resolvedDriverId == null) 
        {
            throw new IllegalArgumentException("Driver ID is required");
        }
        return ResponseEntity.ok(service.assignDriver(id, resolvedDriverId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<RideResponse> updateRideStatus(
            @PathVariable Long id,
            @Valid @RequestBody RideStatusUpdateRequest request) 
    {
        return ResponseEntity.ok(service.updateRideStatus(id, request.getStatus()));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<RideResponse> cancelRide(@PathVariable Long id) 
    {
        return ResponseEntity.ok(service.cancelRide(id));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<RideResponse> completeRide(@PathVariable Long id) 
    {
        return ResponseEntity.ok(service.completeRide(id));
    }
}
