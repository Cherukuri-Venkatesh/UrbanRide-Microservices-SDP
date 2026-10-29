package com.klef.ms.sdp.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.klef.ms.sdp.configuration.FeignConfig;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.dto.RideStatusUpdateRequest;

@FeignClient(name = "RideService", configuration = FeignConfig.class)
public interface RideClient {

    @GetMapping("/ride/display/{id}")
    RideResponse getRideById(@PathVariable("id") Long id);

    @GetMapping("/ride/displaybydriver/{driverId}")
    List<RideResponse> getRidesByDriverId(@PathVariable("driverId") Long driverId);

    @PutMapping("/ride/assigndriver/{id}")
    RideResponse assignDriver(
            @PathVariable("id") Long id,
            @RequestParam("driverId") Long driverId);

    @PutMapping("/ride/updatestatus/{id}")
    RideResponse updateRideStatus(
            @PathVariable("id") Long id,
            @RequestBody RideStatusUpdateRequest request);

    @PutMapping("/ride/complete/{id}")
    RideResponse completeRide(@PathVariable("id") Long id);

    @PutMapping("/ride/cancel/{id}")
    RideResponse cancelRide(@PathVariable("id") Long id);
}
