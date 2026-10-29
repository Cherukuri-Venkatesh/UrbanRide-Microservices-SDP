package com.klef.ms.sdp.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.sdp.configuration.FeignConfig;
import com.klef.ms.sdp.dto.RideResponse;

@FeignClient(name = "RideService", configuration = FeignConfig.class)
public interface RideClient {

    @GetMapping("/ride/display/{id}")
    RideResponse getRideById(@PathVariable("id") Long id);

    @GetMapping("/ride/displayall")
    List<RideResponse> getAllRides();

    @GetMapping("/ride/displaybypassenger/{passengerId}")
    List<RideResponse> getRidesByPassengerId(@PathVariable("passengerId") Long passengerId);

    @GetMapping("/ride/displaybydriver/{driverId}")
    List<RideResponse> getRidesByDriverId(@PathVariable("driverId") Long driverId);
}
