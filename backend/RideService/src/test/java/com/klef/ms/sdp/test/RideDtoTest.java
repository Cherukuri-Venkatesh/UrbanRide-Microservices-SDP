package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.dto.RideRequest;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.dto.RideStatusUpdateRequest;
import com.klef.ms.sdp.entity.RideStatus;
import com.klef.ms.sdp.entity.VehicleType;

public class RideDtoTest {

    @BeforeEach
    void setUp() {
        System.out.println("*** Setting Up Ride DTO Test ***");
    }

    @Test
    void testcase1_RideRequestFields() {
        RideRequest request = RideRequest.builder()
                .passengerId(5L)
                .pickupAddress("Ameerpet Metro")
                .pickupLatitude(17.4375)
                .pickupLongitude(78.4483)
                .destinationAddress("Jubilee Hills")
                .destinationLatitude(17.4319)
                .destinationLongitude(78.4073)
                .vehicleType(VehicleType.AUTO)
                .build();

        assertNotNull(request);
        assertEquals(5L, request.getPassengerId());
        assertEquals("Ameerpet Metro", request.getPickupAddress());
        assertEquals("Jubilee Hills", request.getDestinationAddress());
        assertEquals(17.4375, request.getPickupLatitude(), 0.0001);
        assertEquals(78.4483, request.getPickupLongitude(), 0.0001);
        assertEquals(17.4319, request.getDestinationLatitude(), 0.0001);
        assertEquals(78.4073, request.getDestinationLongitude(), 0.0001);
        assertEquals(VehicleType.AUTO, request.getVehicleType());
        System.out.println("TC-1 Passed: RideRequest attributes verified");
    }

    @Test
    void testcase2_RideStatusUpdateRequest() {
        RideStatusUpdateRequest request = RideStatusUpdateRequest.builder()
                .status(RideStatus.COMPLETED)
                .build();

        assertNotNull(request);
        assertEquals(RideStatus.COMPLETED, request.getStatus());

        request.setStatus(RideStatus.CANCELLED);
        assertEquals(RideStatus.CANCELLED, request.getStatus());
        System.out.println("TC-2 Passed: RideStatusUpdateRequest verified");
    }

    @Test
    void testcase3_RideResponseMapping() {
        RideResponse response = RideResponse.builder()
                .id(100L)
                .passengerId(1L)
                .driverId(2L)
                .pickupAddress("Airport")
                .destinationAddress("Gachibowli")
                .distance(30.5)
                .estimatedDuration(45)
                .estimatedFare(550.0)
                .finalFare(550.0)
                .vehicleType(VehicleType.CAB_PREMIUM)
                .status(RideStatus.BOOKED)
                .build();

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("Airport", response.getPickupAddress());
        assertEquals(30.5, response.getDistance(), 0.01);
        assertEquals(550.0, response.getFinalFare(), 0.01);
        assertEquals(VehicleType.CAB_PREMIUM, response.getVehicleType());
        assertEquals(RideStatus.BOOKED, response.getStatus());
        System.out.println("TC-3 Passed: RideResponse attributes verified");
    }

    @Test
    void testcase4_DtoNullSafety() {
        RideRequest emptyReq = new RideRequest();
        assertNull(emptyReq.getPickupAddress());
        assertNull(emptyReq.getDestinationAddress());
        assertNull(emptyReq.getVehicleType());

        RideStatusUpdateRequest emptyStatus = new RideStatusUpdateRequest();
        assertNull(emptyStatus.getStatus());
        System.out.println("TC-4 Passed: Ride DTO null safety verified");
    }
}
