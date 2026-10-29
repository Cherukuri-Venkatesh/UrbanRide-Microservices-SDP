package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.entity.Driver;

public class DriverEntityTest {

    private Driver driver;

    @BeforeAll
    static void initAll() {
        System.out.println("***** DriverEntity JUnit Tests Started *****");
    }

    @BeforeEach
    void setUp() {
        System.out.println("*** Setting Up Driver Entity ***");
        driver = Driver.builder()
                .userId(101L)
                .available(true)
                .latitude(17.3850)
                .longitude(78.4867)
                .lastLocationUpdate(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testcase1_DriverNotNull() {
        assertNotNull(driver);
        System.out.println("TC-1 Passed: Driver instance is not null");
    }

    @Test
    void testcase2_DriverAttributes() {
        assertEquals(101L, driver.getUserId());
        assertTrue(driver.getAvailable());
        assertEquals(17.3850, driver.getLatitude(), 0.0001);
        assertEquals(78.4867, driver.getLongitude(), 0.0001);
        assertNotNull(driver.getLastLocationUpdate());
        assertNotNull(driver.getUpdatedAt());
        System.out.println("TC-2 Passed: Driver attributes verified");
    }

    @Test
    void testcase3_AvailabilityToggle() {
        driver.setAvailable(false);
        assertFalse(driver.getAvailable());

        driver.setAvailable(true);
        assertTrue(driver.getAvailable());
        System.out.println("TC-3 Passed: Driver availability toggle works correctly");
    }

    @Test
    void testcase4_UpdateLocationCoordinates() {
        driver.setLatitude(12.9716);
        driver.setLongitude(77.5946);

        assertEquals(12.9716, driver.getLatitude(), 0.0001);
        assertEquals(77.5946, driver.getLongitude(), 0.0001);
        System.out.println("TC-4 Passed: Driver coordinate update works");
    }

    @Test
    void testcase5_DriverEquality() {
        Driver sameDriver = Driver.builder()
                .userId(101L)
                .available(true)
                .latitude(17.3850)
                .longitude(78.4867)
                .lastLocationUpdate(driver.getLastLocationUpdate())
                .updatedAt(driver.getUpdatedAt())
                .build();

        assertEquals(driver, sameDriver);

        Driver otherDriver = Driver.builder()
                .userId(102L)
                .available(false)
                .latitude(0.0)
                .longitude(0.0)
                .build();

        assertNotEquals(driver, otherDriver);
        System.out.println("TC-5 Passed: Driver equality verified");
    }

    @Test
    void testcase6_UninitializedDriver() {
        Driver emptyDriver = new Driver();
        assertNull(emptyDriver.getUserId());
        assertNull(emptyDriver.getAvailable());
        assertNull(emptyDriver.getLatitude());
        assertNull(emptyDriver.getLongitude());
        System.out.println("TC-6 Passed: Uninitialized driver fields are null");
    }
}
