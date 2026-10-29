package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.entity.VehicleType;

public class RideFareCalculationTest {

    @BeforeAll
    static void initAll() {
        System.out.println("***** RideFareCalculation JUnit Tests Started *****");
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = R * c;

        if (distance < 0.1) {
            distance = 1.0;
        }
        return Math.round(distance * 100.0) / 100.0;
    }

    private int calculateEstimatedDuration(double distanceKm) {
        int minutes = (int) Math.round(distanceKm * 2.5) + 3;
        return Math.max(5, minutes);
    }

    private double calculateFare(VehicleType vehicleType, double distance) {
        if (vehicleType == null) {
            throw new IllegalArgumentException("Vehicle type cannot be null");
        }
        double baseFare;
        double perKmRate;

        switch (vehicleType) {
            case BIKE -> {
                baseFare = 20.0;
                perKmRate = 8.0;
            }
            case AUTO -> {
                baseFare = 30.0;
                perKmRate = 12.0;
            }
            case CAB -> {
                baseFare = 50.0;
                perKmRate = 18.0;
            }
            case CAB_PREMIUM -> {
                baseFare = 70.0;
                perKmRate = 25.0;
            }
            default -> throw new IllegalArgumentException("Unsupported vehicle type: " + vehicleType);
        }

        double fare = baseFare + (distance * perKmRate);
        return Math.round(fare * 100.0) / 100.0;
    }

    @Test
    void testcase1_BikeFareCalculation() {

        double fare = calculateFare(VehicleType.BIKE, 10.0);
        assertEquals(100.0, fare, 0.01);
        System.out.println("TC-1 Passed: Bike fare for 10 km = " + fare);
    }

    @Test
    void testcase2_AutoFareCalculation() {

        double fare = calculateFare(VehicleType.AUTO, 5.0);
        assertEquals(90.0, fare, 0.01);
        System.out.println("TC-2 Passed: Auto fare for 5 km = " + fare);
    }

    @Test
    void testcase3_CabFareCalculation() {

        double fare = calculateFare(VehicleType.CAB, 15.0);
        assertEquals(320.0, fare, 0.01);
        System.out.println("TC-3 Passed: Cab fare for 15 km = " + fare);
    }

    @Test
    void testcase4_CabPremiumFareCalculation() {

        double fare = calculateFare(VehicleType.CAB_PREMIUM, 20.0);
        assertEquals(570.0, fare, 0.01);
        System.out.println("TC-4 Passed: Cab Premium fare for 20 km = " + fare);
    }

    @Test
    void testcase5_ZeroDistanceBaseFare() {

        assertEquals(20.0, calculateFare(VehicleType.BIKE, 0.0), 0.01);
        assertEquals(30.0, calculateFare(VehicleType.AUTO, 0.0), 0.01);
        assertEquals(50.0, calculateFare(VehicleType.CAB, 0.0), 0.01);
        assertEquals(70.0, calculateFare(VehicleType.CAB_PREMIUM, 0.0), 0.01);
        System.out.println("TC-5 Passed: Base fares for zero distance verified");
    }

    @Test
    void testcase6_DistanceCalculationSameCoordinates() {

        double dist = calculateDistance(17.3850, 78.4867, 17.3850, 78.4867);
        assertEquals(1.0, dist, 0.01);
        System.out.println("TC-6 Passed: Minimum distance for same coordinates verified");
    }

    @Test
    void testcase7_DistanceCalculationKnownPoints() {

        double dist = calculateDistance(17.3850, 78.4867, 17.4399, 78.4983);
        assertTrue(dist > 5.0 && dist < 8.0, "Distance should be approx 6 km");
        System.out.println("TC-7 Passed: Calculated distance between known points = " + dist + " km");
    }

    @Test
    void testcase8_EstimatedDurationCalculation() {
        int durationShort = calculateEstimatedDuration(2.0);
        assertTrue(durationShort >= 5, "Min duration is 5 min");

        int durationLong = calculateEstimatedDuration(20.0);
        assertEquals(53, durationLong);
        System.out.println("TC-8 Passed: Duration calculation verified");
    }

    @Test
    void testcase9_NullVehicleTypeThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> calculateFare(null, 10.0));
        System.out.println("TC-9 Passed: Null vehicle type throws IllegalArgumentException");
    }
}
