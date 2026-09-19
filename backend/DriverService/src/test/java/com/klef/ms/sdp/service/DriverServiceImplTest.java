package com.klef.ms.sdp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.ms.sdp.dto.DriverAvailabilityRequest;
import com.klef.ms.sdp.dto.DriverLocationRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.dto.VehicleRequest;
import com.klef.ms.sdp.dto.VehicleResponse;
import com.klef.ms.sdp.entity.Driver;
import com.klef.ms.sdp.entity.Vehicle;
import com.klef.ms.sdp.entity.VehicleStatus;
import com.klef.ms.sdp.entity.VehicleType;
import com.klef.ms.sdp.exception.BadRequestException;
import com.klef.ms.sdp.exception.ForbiddenException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.DriverRepository;
import com.klef.ms.sdp.repository.VehicleRepository;

@ExtendWith(MockitoExtension.class)
class DriverServiceImplTest {

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private DriverServiceImpl driverService;

    private Driver driver;
    private Vehicle vehicle1;
    private Vehicle vehicle2;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();
        driver = Driver.builder()
                .userId(101L)
                .available(true)
                .latitude(12.9716)
                .longitude(77.5946)
                .lastLocationUpdate(now)
                .updatedAt(now)
                .build();

        vehicle1 = Vehicle.builder()
                .id(1L)
                .userId(101L)
                .vehicleType(VehicleType.CAB)
                .vehicleNumber("KA01AB1234")
                .status(VehicleStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();

        vehicle2 = Vehicle.builder()
                .id(2L)
                .userId(101L)
                .vehicleType(VehicleType.BIKE)
                .vehicleNumber("KA01CD5678")
                .status(VehicleStatus.INACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    // 1. Driver record can be created
    @Test
    void testCreateDriver_Success() {
        when(driverRepository.existsById(102L)).thenReturn(false);
        when(driverRepository.save(any(Driver.class))).thenAnswer(i -> i.getArgument(0));

        DriverResponse response = driverService.createDriver(102L);

        assertNotNull(response);
        assertEquals(102L, response.getUserId());
        assertFalse(response.getAvailable());
        assertEquals(0.0, response.getLatitude());
        assertEquals(0.0, response.getLongitude());
        assertNotNull(response.getLastLocationUpdate());
        assertNotNull(response.getUpdatedAt());
        verify(driverRepository).save(any(Driver.class));
    }

    @Test
    void testCreateDriver_AlreadyExists() {
        when(driverRepository.existsById(101L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> driverService.createDriver(101L));
        verify(driverRepository, never()).save(any(Driver.class));
    }

    // 2. Driver can be retrieved by userId
    @Test
    void testGetDriverById_Success() {
        when(driverRepository.findById(101L)).thenReturn(Optional.of(driver));

        DriverResponse response = driverService.getDriverById(101L);

        assertNotNull(response);
        assertEquals(101L, response.getUserId());
        assertTrue(response.getAvailable());
    }

    @Test
    void testGetDriverById_NotFound() {
        when(driverRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> driverService.getDriverById(999L));
    }

    // 3. Driver operational information can be updated
    @Test
    void testUpdateDriver_Success() {
        when(driverRepository.findById(101L)).thenReturn(Optional.of(driver));
        when(driverRepository.save(any(Driver.class))).thenAnswer(i -> i.getArgument(0));

        DriverResponse updateReq = DriverResponse.builder()
                .userId(999L) // Should not overwrite 101L
                .available(false)
                .latitude(13.0)
                .longitude(77.6)
                .build();

        DriverResponse response = driverService.updateDriver(101L, updateReq);

        assertNotNull(response);
        assertEquals(101L, response.getUserId()); // Protected identity
        assertFalse(response.getAvailable());
        assertEquals(13.0, response.getLatitude());
        assertEquals(77.6, response.getLongitude());
    }

    // 4. Driver availability can be changed
    @Test
    void testUpdateAvailability_Success() {
        when(driverRepository.findById(101L)).thenReturn(Optional.of(driver));
        when(driverRepository.save(any(Driver.class))).thenAnswer(i -> i.getArgument(0));

        DriverAvailabilityRequest request = DriverAvailabilityRequest.builder()
                .available(false)
                .build();

        DriverResponse response = driverService.updateAvailability(101L, request);

        assertFalse(response.getAvailable());
        verify(driverRepository).save(driver);
    }

    // 5. Driver location can be updated
    // 6. Location update updates lastLocationUpdate
    @Test
    void testUpdateLocation_Success() {
        when(driverRepository.findById(101L)).thenReturn(Optional.of(driver));
        when(driverRepository.save(any(Driver.class))).thenAnswer(i -> i.getArgument(0));

        DriverLocationRequest request = DriverLocationRequest.builder()
                .latitude(13.0827)
                .longitude(80.2707)
                .build();

        DriverResponse response = driverService.updateLocation(101L, request);

        assertEquals(13.0827, response.getLatitude());
        assertEquals(80.2707, response.getLongitude());
        assertNotNull(response.getLastLocationUpdate());
        assertNotNull(response.getUpdatedAt());
    }

    // 7. Nearby lookup considers only available drivers
    // 8. Nearby lookup calculates Haversine distance
    // 9. Nearby drivers are ordered by distance
    @Test
    void testGetNearbyDrivers_Success() {
        LocalDateTime now = LocalDateTime.now();
        // Base coordinate: 12.9716, 77.5946 (Bangalore)
        // Close driver (~1.5 km): 12.9800, 77.5900
        Driver closeDriver = Driver.builder()
                .userId(201L)
                .available(true)
                .latitude(12.9800)
                .longitude(77.5900)
                .lastLocationUpdate(now)
                .updatedAt(now)
                .build();

        // Medium driver (~5 km): 13.0100, 77.6100
        Driver mediumDriver = Driver.builder()
                .userId(202L)
                .available(true)
                .latitude(13.0100)
                .longitude(77.6100)
                .lastLocationUpdate(now)
                .updatedAt(now)
                .build();

        // Far driver (~50 km): 13.3000, 77.8000
        Driver farDriver = Driver.builder()
                .userId(203L)
                .available(true)
                .latitude(13.3000)
                .longitude(77.8000)
                .lastLocationUpdate(now)
                .updatedAt(now)
                .build();

        when(driverRepository.findByAvailableTrue()).thenReturn(Arrays.asList(farDriver, mediumDriver, closeDriver));

        List<DriverResponse> nearby = driverService.getNearbyDrivers(12.9716, 77.5946, 10.0);

        assertEquals(2, nearby.size());
        assertEquals(201L, nearby.get(0).getUserId()); // Closest first
        assertEquals(202L, nearby.get(1).getUserId()); // Second closest
    }

    // 10. Driver can add a vehicle
    // First vehicle becomes ACTIVE
    @Test
    void testAddVehicle_FirstVehicleIsActive() {
        when(driverRepository.existsById(101L)).thenReturn(true);
        when(vehicleRepository.countByUserId(101L)).thenReturn(0L);
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(i -> {
            Vehicle v = i.getArgument(0);
            v.setId(10L);
            return v;
        });

        VehicleRequest request = VehicleRequest.builder()
                .vehicleType(VehicleType.CAB)
                .vehicleNumber("KA01XY9999")
                .build();

        VehicleResponse response = driverService.addVehicle(101L, request);

        assertNotNull(response);
        assertEquals(VehicleStatus.ACTIVE, response.getStatus());
        assertEquals(101L, response.getUserId());
        assertEquals("KA01XY9999", response.getVehicleNumber());
    }

    // Subsequent vehicle becomes INACTIVE
    @Test
    void testAddVehicle_SubsequentVehicleIsInactive() {
        when(driverRepository.existsById(101L)).thenReturn(true);
        when(vehicleRepository.countByUserId(101L)).thenReturn(1L);
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(i -> {
            Vehicle v = i.getArgument(0);
            v.setId(11L);
            return v;
        });

        VehicleRequest request = VehicleRequest.builder()
                .vehicleType(VehicleType.AUTO)
                .vehicleNumber("KA01AZ1111")
                .build();

        VehicleResponse response = driverService.addVehicle(101L, request);

        assertEquals(VehicleStatus.INACTIVE, response.getStatus());
    }

    // 11. Driver cannot add more than 5 vehicles
    @Test
    void testAddVehicle_MaxFiveVehiclesLimit() {
        when(driverRepository.existsById(101L)).thenReturn(true);
        when(vehicleRepository.countByUserId(101L)).thenReturn(5L);

        VehicleRequest request = VehicleRequest.builder()
                .vehicleType(VehicleType.CAB)
                .vehicleNumber("KA01XY9999")
                .build();

        assertThrows(BadRequestException.class, () -> driverService.addVehicle(101L, request));
    }

    // 12. Driver can retrieve own vehicles
    @Test
    void testGetVehiclesByDriver_Success() {
        when(driverRepository.existsById(101L)).thenReturn(true);
        when(vehicleRepository.findByUserId(101L)).thenReturn(Arrays.asList(vehicle1, vehicle2));

        List<VehicleResponse> list = driverService.getVehiclesByDriver(101L);

        assertEquals(2, list.size());
    }

    // 13. Driver cannot modify another driver's vehicle
    @Test
    void testUpdateVehicle_BelongsToAnotherDriver() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle1)); // owned by 101L

        VehicleRequest request = VehicleRequest.builder()
                .vehicleType(VehicleType.CAB_PREMIUM)
                .vehicleNumber("KA01NEW123")
                .build();

        // 999L is not the owner
        assertThrows(ForbiddenException.class, () -> driverService.updateVehicle(999L, 1L, request));
    }

    // 14. Driver can activate a vehicle
    // 15. Only one vehicle per driver can be ACTIVE
    // 16. Activating another vehicle deactivates the previous active vehicle
    @Test
    void testActivateVehicle_DeactivatesPreviousActiveVehicle() {
        when(vehicleRepository.findById(2L)).thenReturn(Optional.of(vehicle2)); // inactive
        when(vehicleRepository.findByUserIdAndStatus(101L, VehicleStatus.ACTIVE)).thenReturn(Optional.of(vehicle1)); // active
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(i -> i.getArgument(0));

        VehicleResponse response = driverService.activateVehicle(101L, 2L);

        assertEquals(VehicleStatus.ACTIVE, response.getStatus());
        assertEquals(VehicleStatus.INACTIVE, vehicle1.getStatus()); // previous active vehicle was deactivated
        verify(vehicleRepository, times(2)).save(any(Vehicle.class));
    }

    // 17. Driver can deactivate own active vehicle
    @Test
    void testDeactivateVehicle_Success() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle1));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(i -> i.getArgument(0));

        VehicleResponse response = driverService.deactivateVehicle(101L, 1L);

        assertEquals(VehicleStatus.INACTIVE, response.getStatus());
    }

    // 18. Driver cannot activate another driver's vehicle
    @Test
    void testActivateVehicle_ForbiddenForNonOwner() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle1)); // owned by 101L

        assertThrows(ForbiddenException.class, () -> driverService.activateVehicle(999L, 1L));
    }

    // 19. Driver-side accept operation
    @Test
    void testAcceptRide_Success() {
        when(driverRepository.findById(101L)).thenReturn(Optional.of(driver));
        when(driverRepository.save(any(Driver.class))).thenAnswer(i -> i.getArgument(0));

        DriverResponse response = driverService.acceptRide(101L, 501L);

        assertFalse(response.getAvailable()); // Driver becomes unavailable while servicing ride
        verify(driverRepository).save(driver);
    }

    @Test
    void testAcceptRide_WhenAlreadyUnavailable_ThrowsBadRequest() {
        driver.setAvailable(false);
        when(driverRepository.findById(101L)).thenReturn(Optional.of(driver));

        assertThrows(BadRequestException.class, () -> driverService.acceptRide(101L, 501L));
    }

    // 20. Driver-side reject operation
    @Test
    void testRejectRide_Success() {
        when(driverRepository.findById(101L)).thenReturn(Optional.of(driver));
        when(driverRepository.save(any(Driver.class))).thenAnswer(i -> i.getArgument(0));

        DriverResponse response = driverService.rejectRide(101L, 501L);

        assertTrue(response.getAvailable());
        verify(driverRepository).save(driver);
    }
}
