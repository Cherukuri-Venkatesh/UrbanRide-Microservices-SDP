package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.entity.Vehicle;
import com.klef.ms.sdp.entity.VehicleStatus;
import com.klef.ms.sdp.entity.VehicleType;

public class VehicleEntityTest {

    private Vehicle vehicle;

    @BeforeEach
    void setUp() {
        System.out.println("*** Setting Up Vehicle Entity Test ***");
        vehicle = Vehicle.builder()
                .id(1L)
                .userId(101L)
                .vehicleType(VehicleType.CAB)
                .vehicleNumber("AP09-AB-1234")
                .status(VehicleStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testcase1_VehicleNotNull() {
        assertNotNull(vehicle);
        assertEquals(1L, vehicle.getId());
        assertEquals(101L, vehicle.getUserId());
        assertEquals(VehicleType.CAB, vehicle.getVehicleType());
        assertEquals("AP09-AB-1234", vehicle.getVehicleNumber());
        assertEquals(VehicleStatus.ACTIVE, vehicle.getStatus());
        System.out.println("TC-1 Passed: Vehicle fields verified");
    }

    @Test
    void testcase2_VehicleStatusUpdate() {
        vehicle.setStatus(VehicleStatus.INACTIVE);
        assertEquals(VehicleStatus.INACTIVE, vehicle.getStatus());

        vehicle.setStatus(VehicleStatus.ACTIVE);
        assertEquals(VehicleStatus.ACTIVE, vehicle.getStatus());
        System.out.println("TC-2 Passed: Vehicle status transition verified");
    }

    @Test
    void testcase3_VehicleTypeAssignment() {
        vehicle.setVehicleType(VehicleType.CAB_PREMIUM);
        assertEquals(VehicleType.CAB_PREMIUM, vehicle.getVehicleType());

        vehicle.setVehicleType(VehicleType.AUTO);
        assertEquals(VehicleType.AUTO, vehicle.getVehicleType());

        vehicle.setVehicleType(VehicleType.BIKE);
        assertEquals(VehicleType.BIKE, vehicle.getVehicleType());
        System.out.println("TC-3 Passed: Vehicle type assignments verified");
    }

    @Test
    void testcase4_UninitializedVehicle() {
        Vehicle empty = new Vehicle();
        assertNull(empty.getId());
        assertNull(empty.getUserId());
        assertNull(empty.getVehicleNumber());
        assertNull(empty.getStatus());
        System.out.println("TC-4 Passed: Uninitialized vehicle fields are null");
    }
}
