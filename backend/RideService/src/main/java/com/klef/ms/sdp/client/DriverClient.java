package com.klef.ms.sdp.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.klef.ms.sdp.configuration.FeignConfig;
import com.klef.ms.sdp.dto.DriverAvailabilityRequest;
import com.klef.ms.sdp.dto.DriverResponse;

@FeignClient(name = "DriverService", configuration = FeignConfig.class)
public interface DriverClient {

    @GetMapping("/api/drivers/display/{id}")
    DriverResponse getDriverById(@PathVariable("id") Long id);

    @GetMapping("/api/drivers/displayall")
    List<DriverResponse> getAllDrivers();

    @GetMapping("/api/drivers/nearby")
    List<DriverResponse> getNearbyDrivers(
            @RequestParam("lat") Double lat,
            @RequestParam("lon") Double lon,
            @RequestParam("radius") Double radius);

    @PutMapping("/api/drivers/updateavailability/{id}")
    DriverResponse updateAvailability(
            @PathVariable("id") Long id,
            @RequestBody DriverAvailabilityRequest request);
}
