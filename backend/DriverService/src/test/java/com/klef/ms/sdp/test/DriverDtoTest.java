package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.dto.DriverAvailabilityRequest;
import com.klef.ms.sdp.dto.DriverLocationRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.dto.VehicleRequest;
import com.klef.ms.sdp.dto.VehicleResponse;
import com.klef.ms.sdp.entity.VehicleStatus;
import com.klef.ms.sdp.entity.VehicleType;

public class DriverDtoTest {

    @BeforeEach
    void setUp() {
        System.out.println("*** Setting Up Driver DTO Test ***");
    }

    @Test
    void testcase1_DriverLocationRequest() {
        DriverLocationRequest request = DriverLocationRequest.builder()
                .latitude(17.3850)
                .longitude(78.4867)
                .build();

        assertNotNull(request);
        assertEquals(17.3850, request.getLatitude(), 0.0001);
        assertEquals(78.4867, request.getLongitude(), 0.0001);
        System.out.println("TC-1 Passed: DriverLocationRequest fields verified");
    }

    @Test
    void testcase2_DriverAvailabilityRequest() {
        DriverAvailabilityRequest request = DriverAvailabilityRequest.builder()
                .available(true)
                .build();

        assertNotNull(request);
        assertTrue(request.getAvailable());

        request.setAvailable(false);
        assertFalse(request.getAvailable());
        System.out.println("TC-2 Passed: DriverAvailabilityRequest toggle verified");
    }

    @Test
    void testcase3_DriverResponse() {
        DriverResponse response = DriverResponse.builder()
                .userId(101L)
                .available(true)
                .latitude(12.9716)
                .longitude(77.5946)
                .build();

        assertNotNull(response);
        assertEquals(101L, response.getUserId());
        assertTrue(response.getAvailable());
        assertEquals(12.9716, response.getLatitude(), 0.0001);
        assertEquals(77.5946, response.getLongitude(), 0.0001);
        System.out.println("TC-3 Passed: DriverResponse attributes verified");
    }

    @Test
    void testcase4_VehicleRequest() {
        VehicleRequest request = VehicleRequest.builder()
                .vehicleType(VehicleType.CAB)
                .vehicleNumber("TS09-EA-5678")
                .build();

        assertNotNull(request);
        assertEquals(VehicleType.CAB, request.getVehicleType());
        assertEquals("TS09-EA-5678", request.getVehicleNumber());
        System.out.println("TC-4 Passed: VehicleRequest fields verified");
    }

    @Test
    void testcase5_VehicleResponse() {
        VehicleResponse response = VehicleResponse.builder()
                .id(1L)
                .userId(101L)
                .vehicleType(VehicleType.CAB_PREMIUM)
                .vehicleNumber("AP10-CD-9999")
                .status(VehicleStatus.ACTIVE)
                .build();

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(VehicleType.CAB_PREMIUM, response.getVehicleType());
        assertEquals("AP10-CD-9999", response.getVehicleNumber());
        assertEquals(VehicleStatus.ACTIVE, response.getStatus());
        System.out.println("TC-5 Passed: VehicleResponse fields verified");
    }

    @Test
    void testcase6_DtoNullSafety() {
        DriverLocationRequest emptyLoc = new DriverLocationRequest();
        assertNull(emptyLoc.getLatitude());
        assertNull(emptyLoc.getLongitude());

        DriverAvailabilityRequest emptyAvail = new DriverAvailabilityRequest();
        assertNull(emptyAvail.getAvailable());
        System.out.println("TC-6 Passed: Driver DTO null safety verified");
    }
}
