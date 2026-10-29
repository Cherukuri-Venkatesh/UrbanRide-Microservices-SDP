package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.entity.Ride;
import com.klef.ms.sdp.entity.RideStatus;
import com.klef.ms.sdp.entity.VehicleType;

public class RideEntityTest {

    private Ride ride;

    @BeforeAll
    static void initAll() {
        System.out.println("***** RideEntity JUnit Tests Started *****");
    }

    @BeforeEach
    void setUp() {
        System.out.println("*** Setting Up Ride Entity ***");
        ride = Ride.builder()
                .id(1L)
                .passengerId(10L)
                .driverId(20L)
                .pickupAddress("Secunderabad Station")
                .pickupLatitude(17.4399)
                .pickupLongitude(78.4983)
                .destinationAddress("Hitec City")
                .destinationLatitude(17.4435)
                .destinationLongitude(78.3772)
                .distance(15.2)
                .estimatedDuration(35)
                .estimatedFare(323.6)
                .finalFare(323.6)
                .vehicleType(VehicleType.CAB)
                .status(RideStatus.BOOKED)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testcase1_RideNotNull() {
        assertNotNull(ride);
        System.out.println("TC-1 Passed: Ride instance is not null");
    }

    @Test
    void testcase2_RideAttributes() {
        assertEquals(1L, ride.getId());
        assertEquals(10L, ride.getPassengerId());
        assertEquals(20L, ride.getDriverId());
        assertEquals("Secunderabad Station", ride.getPickupAddress());
        assertEquals("Hitec City", ride.getDestinationAddress());
        assertEquals(15.2, ride.getDistance(), 0.01);
        assertEquals(35, ride.getEstimatedDuration());
        assertEquals(323.6, ride.getEstimatedFare(), 0.01);
        assertEquals(VehicleType.CAB, ride.getVehicleType());
        assertEquals(RideStatus.BOOKED, ride.getStatus());
        System.out.println("TC-2 Passed: Ride attributes match expected values");
    }

    @Test
    void testcase3_RideStatusTransitions() {
        ride.setStatus(RideStatus.IN_PROGRESS);
        ride.setStartedAt(LocalDateTime.now());
        assertEquals(RideStatus.IN_PROGRESS, ride.getStatus());
        assertNotNull(ride.getStartedAt());

        ride.setStatus(RideStatus.COMPLETED);
        ride.setCompletedAt(LocalDateTime.now());
        assertEquals(RideStatus.COMPLETED, ride.getStatus());
        assertNotNull(ride.getCompletedAt());

        ride.setStatus(RideStatus.CANCELLED);
        assertEquals(RideStatus.CANCELLED, ride.getStatus());
        System.out.println("TC-3 Passed: Ride status lifecycle verified");
    }

    @Test
    void testcase4_UpdateFare() {
        ride.setFinalFare(350.0);
        assertEquals(350.0, ride.getFinalFare(), 0.01);
        System.out.println("TC-4 Passed: Final fare updated successfully");
    }

    @Test
    void testcase5_RideEquality() {
        Ride sameRide = Ride.builder()
                .id(1L)
                .passengerId(10L)
                .driverId(20L)
                .pickupAddress("Secunderabad Station")
                .pickupLatitude(17.4399)
                .pickupLongitude(78.4983)
                .destinationAddress("Hitec City")
                .destinationLatitude(17.4435)
                .destinationLongitude(78.3772)
                .distance(15.2)
                .estimatedDuration(35)
                .estimatedFare(323.6)
                .finalFare(323.6)
                .vehicleType(VehicleType.CAB)
                .status(RideStatus.BOOKED)
                .createdAt(ride.getCreatedAt())
                .updatedAt(ride.getUpdatedAt())
                .build();

        assertEquals(ride, sameRide);

        Ride differentRide = Ride.builder()
                .id(2L)
                .passengerId(11L)
                .build();

        assertNotEquals(ride, differentRide);
        System.out.println("TC-5 Passed: Ride equality and inequality verified");
    }

    @Test
    void testcase6_UninitializedRide() {
        Ride empty = new Ride();
        assertNull(empty.getId());
        assertNull(empty.getPassengerId());
        assertNull(empty.getPickupAddress());
        assertNull(empty.getStatus());
        System.out.println("TC-6 Passed: Uninitialized ride fields are null");
    }
}
