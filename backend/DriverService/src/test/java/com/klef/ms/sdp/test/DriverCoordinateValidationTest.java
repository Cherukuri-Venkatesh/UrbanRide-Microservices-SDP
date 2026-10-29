package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.exception.BadRequestException;

public class DriverCoordinateValidationTest {

    @BeforeAll
    static void initAll() {
        System.out.println("***** DriverCoordinateValidation JUnit Tests Started *****");
    }

    private void validateCoordinates(Double lat, Double lon) {
        if (lat == null || lon == null) {
            throw new BadRequestException("Coordinates cannot be null");
        }
        if (lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) {
            throw new BadRequestException("Latitude must be between -90 and 90, and longitude between -180 and 180");
        }
    }

    @Test
    void testcase1_ValidCoordinates() {
        validateCoordinates(17.3850, 78.4867);
        validateCoordinates(12.9716, 77.5946);
        validateCoordinates(0.0, 0.0);
        System.out.println("TC-1 Passed: Valid coordinates accepted");
    }

    @Test
    void testcase2_BoundaryCoordinates() {
        validateCoordinates(90.0, 180.0);
        validateCoordinates(-90.0, -180.0);
        validateCoordinates(90.0, -180.0);
        validateCoordinates(-90.0, 180.0);
        System.out.println("TC-2 Passed: Boundary coordinates accepted");
    }

    @Test
    void testcase3_LatitudeTooHigh() {
        assertThrows(BadRequestException.class, () -> validateCoordinates(90.0001, 78.0));
        System.out.println("TC-3 Passed: Latitude > 90 correctly throws BadRequestException");
    }

    @Test
    void testcase4_LatitudeTooLow() {
        assertThrows(BadRequestException.class, () -> validateCoordinates(-90.0001, 78.0));
        System.out.println("TC-4 Passed: Latitude < -90 correctly throws BadRequestException");
    }

    @Test
    void testcase5_LongitudeTooHigh() {
        assertThrows(BadRequestException.class, () -> validateCoordinates(17.0, 180.0001));
        System.out.println("TC-5 Passed: Longitude > 180 correctly throws BadRequestException");
    }

    @Test
    void testcase6_LongitudeTooLow() {
        assertThrows(BadRequestException.class, () -> validateCoordinates(17.0, -180.0001));
        System.out.println("TC-6 Passed: Longitude < -180 correctly throws BadRequestException");
    }

    @Test
    void testcase7_NullCoordinates() {
        assertThrows(BadRequestException.class, () -> validateCoordinates(null, 78.0));
        assertThrows(BadRequestException.class, () -> validateCoordinates(17.0, null));
        System.out.println("TC-7 Passed: Null coordinates correctly throw BadRequestException");
    }
}
