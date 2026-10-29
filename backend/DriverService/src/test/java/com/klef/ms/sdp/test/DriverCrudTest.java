package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.entity.Driver;
import com.klef.ms.sdp.entity.Vehicle;
import com.klef.ms.sdp.entity.VehicleStatus;
import com.klef.ms.sdp.entity.VehicleType;

public class DriverCrudTest {

    private Map<Long, Driver> driverDb;
    private Map<Long, Vehicle> vehicleDb;
    private long vehicleSequence;

    @BeforeEach
    void setUp() {
        driverDb = new HashMap<>();
        vehicleDb = new HashMap<>();
        vehicleSequence = 1L;
    }

    @Test
    void testCreateDriver() {
        Driver driver = Driver.builder()
                .userId(101L)
                .available(true)
                .latitude(17.3850)
                .longitude(78.4867)
                .lastLocationUpdate(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        driverDb.put(driver.getUserId(), driver);

        assertNotNull(driver.getUserId());
        assertEquals(1, driverDb.size());
        assertTrue(driverDb.get(101L).getAvailable());
    }

    @Test
    void testReadDriver() {
        Driver driver = Driver.builder()
                .userId(102L)
                .available(false)
                .latitude(12.9716)
                .longitude(77.5946)
                .lastLocationUpdate(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        driverDb.put(driver.getUserId(), driver);

        Driver found = driverDb.get(102L);
        assertNotNull(found);
        assertEquals(12.9716, found.getLatitude());
        assertFalse(found.getAvailable());
    }

    @Test
    void testUpdateDriverLocationAndAvailability() {
        Driver driver = Driver.builder()
                .userId(103L)
                .available(false)
                .latitude(12.9716)
                .longitude(77.5946)
                .lastLocationUpdate(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        driverDb.put(driver.getUserId(), driver);

        Driver existing = driverDb.get(103L);
        existing.setAvailable(true);
        existing.setLatitude(12.9800);
        existing.setLongitude(77.6000);
        existing.setLastLocationUpdate(LocalDateTime.now());
        driverDb.put(existing.getUserId(), existing);

        Driver updated = driverDb.get(103L);
        assertTrue(updated.getAvailable());
        assertEquals(12.9800, updated.getLatitude());
    }

    @Test
    void testDeleteDriver() {
        Driver driver = Driver.builder()
                .userId(104L)
                .available(true)
                .latitude(0.0)
                .longitude(0.0)
                .lastLocationUpdate(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        driverDb.put(driver.getUserId(), driver);
        assertEquals(1, driverDb.size());

        driverDb.remove(104L);
        assertTrue(driverDb.isEmpty());
        assertNull(driverDb.get(104L));
    }

    @Test
    void testCreateVehicle() {
        Vehicle vehicle = Vehicle.builder()
                .id(vehicleSequence++)
                .userId(101L)
                .vehicleType(VehicleType.CAB)
                .vehicleNumber("KA01AB1234")
                .status(VehicleStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        vehicleDb.put(vehicle.getId(), vehicle);

        assertEquals(1, vehicleDb.size());
        assertEquals("KA01AB1234", vehicleDb.get(vehicle.getId()).getVehicleNumber());
    }

    @Test
    void testReadVehicle() {
        Vehicle vehicle = Vehicle.builder()
                .id(vehicleSequence++)
                .userId(102L)
                .vehicleType(VehicleType.BIKE)
                .vehicleNumber("TS09CD5678")
                .status(VehicleStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        vehicleDb.put(vehicle.getId(), vehicle);

        Vehicle found = vehicleDb.get(vehicle.getId());
        assertNotNull(found);
        assertEquals(VehicleType.BIKE, found.getVehicleType());
        assertEquals(VehicleStatus.ACTIVE, found.getStatus());
    }

    @Test
    void testUpdateVehicleStatus() {
        Vehicle vehicle = Vehicle.builder()
                .id(vehicleSequence++)
                .userId(103L)
                .vehicleType(VehicleType.AUTO)
                .vehicleNumber("AP28EF9012")
                .status(VehicleStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        vehicleDb.put(vehicle.getId(), vehicle);

        Vehicle existing = vehicleDb.get(vehicle.getId());
        existing.setStatus(VehicleStatus.INACTIVE);
        existing.setUpdatedAt(LocalDateTime.now());
        vehicleDb.put(existing.getId(), existing);

        Vehicle updated = vehicleDb.get(vehicle.getId());
        assertEquals(VehicleStatus.INACTIVE, updated.getStatus());
    }

    @Test
    void testDeleteVehicle() {
        Vehicle vehicle = Vehicle.builder()
                .id(vehicleSequence++)
                .userId(104L)
                .vehicleType(VehicleType.CAB_PREMIUM)
                .vehicleNumber("MH02GH3456")
                .status(VehicleStatus.INACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        vehicleDb.put(vehicle.getId(), vehicle);
        assertEquals(1, vehicleDb.size());

        vehicleDb.remove(vehicle.getId());
        assertEquals(0, vehicleDb.size());
        assertNull(vehicleDb.get(vehicle.getId()));
    }
}
