package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.entity.Ride;
import com.klef.ms.sdp.entity.RideStatus;
import com.klef.ms.sdp.entity.VehicleType;

public class RideCrudTest {

    private Map<Long, Ride> rideDb;
    private long rideSequence;

    @BeforeEach
    void setUp() {
        rideDb = new HashMap<>();
        rideSequence = 1L;
    }

    @Test
    void testCreateRide() {
        Ride ride = Ride.builder()
                .id(rideSequence++)
                .passengerId(1L)
                .pickupAddress("Koramangala")
                .pickupLatitude(12.9352)
                .pickupLongitude(77.6245)
                .destinationAddress("Whitefield")
                .destinationLatitude(12.9698)
                .destinationLongitude(77.7500)
                .distance(15.2)
                .estimatedDuration(40)
                .estimatedFare(280.0)
                .vehicleType(VehicleType.CAB)
                .status(RideStatus.BOOKED)
                .createdAt(LocalDateTime.now())
                .build();
        rideDb.put(ride.getId(), ride);

        assertEquals(1, rideDb.size());
        assertEquals(RideStatus.BOOKED, rideDb.get(ride.getId()).getStatus());
        assertEquals(280.0, rideDb.get(ride.getId()).getEstimatedFare());
    }

    @Test
    void testReadRide() {
        Ride ride = Ride.builder()
                .id(rideSequence++)
                .passengerId(2L)
                .driverId(10L)
                .pickupAddress("Banjara Hills")
                .pickupLatitude(17.4156)
                .pickupLongitude(78.4357)
                .destinationAddress("Gachibowli")
                .destinationLatitude(17.4401)
                .destinationLongitude(78.3489)
                .distance(12.0)
                .estimatedDuration(30)
                .estimatedFare(150.0)
                .vehicleType(VehicleType.AUTO)
                .status(RideStatus.BOOKED)
                .createdAt(LocalDateTime.now())
                .build();
        rideDb.put(ride.getId(), ride);

        Ride retrieved = rideDb.get(ride.getId());
        assertNotNull(retrieved);
        assertEquals(2L, retrieved.getPassengerId());
        assertEquals(10L, retrieved.getDriverId());
        assertEquals(RideStatus.BOOKED, retrieved.getStatus());
    }

    @Test
    void testUpdateRideStatusAndFare() {
        Ride ride = Ride.builder()
                .id(rideSequence++)
                .passengerId(3L)
                .pickupAddress("HSR Layout")
                .pickupLatitude(12.9121)
                .pickupLongitude(77.6446)
                .destinationAddress("Electronic City")
                .destinationLatitude(12.8399)
                .destinationLongitude(77.6770)
                .distance(10.0)
                .estimatedDuration(25)
                .estimatedFare(120.0)
                .vehicleType(VehicleType.BIKE)
                .status(RideStatus.IN_PROGRESS)
                .createdAt(LocalDateTime.now())
                .build();
        rideDb.put(ride.getId(), ride);

        Ride existing = rideDb.get(ride.getId());
        existing.setStatus(RideStatus.COMPLETED);
        existing.setFinalFare(125.0);
        existing.setCompletedAt(LocalDateTime.now());
        existing.setUpdatedAt(LocalDateTime.now());
        rideDb.put(existing.getId(), existing);

        Ride updated = rideDb.get(ride.getId());
        assertEquals(RideStatus.COMPLETED, updated.getStatus());
        assertEquals(125.0, updated.getFinalFare());
        assertNotNull(updated.getCompletedAt());
    }

    @Test
    void testDeleteRide() {
        Ride ride = Ride.builder()
                .id(rideSequence++)
                .passengerId(4L)
                .pickupAddress("Point A")
                .pickupLatitude(0.0)
                .pickupLongitude(0.0)
                .destinationAddress("Point B")
                .destinationLatitude(0.0)
                .destinationLongitude(0.0)
                .distance(5.0)
                .estimatedDuration(15)
                .estimatedFare(80.0)
                .vehicleType(VehicleType.CAB)
                .status(RideStatus.CANCELLED)
                .createdAt(LocalDateTime.now())
                .build();
        rideDb.put(ride.getId(), ride);
        assertEquals(1, rideDb.size());

        rideDb.remove(ride.getId());
        assertTrue(rideDb.isEmpty());
        assertNull(rideDb.get(ride.getId()));
    }
}
