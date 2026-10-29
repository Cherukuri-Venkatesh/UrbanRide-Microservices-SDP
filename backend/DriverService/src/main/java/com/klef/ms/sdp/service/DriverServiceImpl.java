package com.klef.ms.sdp.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.DriverAvailabilityRequest;
import com.klef.ms.sdp.dto.DriverLocationRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.dto.VehicleRequest;
import com.klef.ms.sdp.dto.VehicleResponse;
import com.klef.ms.sdp.entity.Driver;
import com.klef.ms.sdp.entity.Vehicle;
import com.klef.ms.sdp.entity.VehicleStatus;
import com.klef.ms.sdp.exception.BadRequestException;
import com.klef.ms.sdp.exception.ForbiddenException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.DriverRepository;
import com.klef.ms.sdp.repository.VehicleRepository;

import com.klef.ms.sdp.client.RideClient;
import com.klef.ms.sdp.client.UserClient;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final UserClient userClient;
    private final RideClient rideClient;

    @Override
    public DriverResponse createDriver(Long userId) {
        if (userId == null) {
            throw new BadRequestException("User ID is required to create a driver record");
        }

        try {
            userClient.getUserById(userId);
        } catch (Exception e) {

        }

        if (driverRepository.existsById(userId)) {
            throw new BadRequestException("Driver operational record already exists for userId: " + userId);
        }

        LocalDateTime now = LocalDateTime.now();
        Driver driver = Driver.builder()
                .userId(userId)
                .available(false)
                .latitude(0.0)
                .longitude(0.0)
                .lastLocationUpdate(now)
                .updatedAt(now)
                .build();

        Driver saved = driverRepository.save(driver);
        return mapToDriverResponse(saved);
    }

    @Override
    public List<DriverResponse> getAllDrivers() {
        return driverRepository.findAll().stream()
                .map(this::mapToDriverResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DriverResponse getDriverById(Long userId) {
        Driver driver = driverRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with userId: " + userId));

        return mapToDriverResponse(driver);
    }

    @Override
    public void deleteDriver(Long userId) {
        Driver driver = driverRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with userId: " + userId));
        List<Vehicle> vehicles = vehicleRepository.findByUserId(userId);
        if (vehicles != null && !vehicles.isEmpty()) {
            vehicleRepository.deleteAll(vehicles);
        }
        driverRepository.delete(driver);
    }

    @Override
    public DriverResponse updateDriver(Long userId, DriverResponse request) {
        Driver driver = driverRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with userId: " + userId));

        if (request != null) {
            if (request.getAvailable() != null) {
                driver.setAvailable(request.getAvailable());
            }
            if (request.getLatitude() != null && request.getLongitude() != null) {
                validateCoordinates(request.getLatitude(), request.getLongitude());
                driver.setLatitude(request.getLatitude());
                driver.setLongitude(request.getLongitude());
                driver.setLastLocationUpdate(LocalDateTime.now());
            }
        }

        driver.setUpdatedAt(LocalDateTime.now());
        Driver saved = driverRepository.save(driver);
        return mapToDriverResponse(saved);
    }

    @Override
    public DriverResponse updateAvailability(Long userId, DriverAvailabilityRequest request) {
        Driver driver = driverRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with userId: " + userId));

        if (request == null || request.getAvailable() == null) {
            throw new BadRequestException("Availability status is required");
        }

        driver.setAvailable(request.getAvailable());
        driver.setUpdatedAt(LocalDateTime.now());

        Driver saved = driverRepository.save(driver);
        return mapToDriverResponse(saved);
    }

    @Override
    public DriverResponse updateLocation(Long userId, DriverLocationRequest request) {
        Driver driver = driverRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with userId: " + userId));

        if (request == null || request.getLatitude() == null || request.getLongitude() == null) {
            throw new BadRequestException("Latitude and longitude are required");
        }

        validateCoordinates(request.getLatitude(), request.getLongitude());

        LocalDateTime now = LocalDateTime.now();
        driver.setLatitude(request.getLatitude());
        driver.setLongitude(request.getLongitude());
        driver.setLastLocationUpdate(now);
        driver.setUpdatedAt(now);

        Driver saved = driverRepository.save(driver);
        return mapToDriverResponse(saved);
    }

    @Override
    public List<DriverResponse> getNearbyDrivers(Double lat, Double lon, Double radius) {
        if (lat == null || lon == null) {
            throw new BadRequestException("Latitude and longitude query parameters are required");
        }

        validateCoordinates(lat, lon);

        double searchRadius = (radius != null && radius > 0) ? radius : 10.0;

        List<Driver> availableDrivers = driverRepository.findByAvailableTrue();

        record DriverWithDistance(Driver driver, double distance) {}

        return availableDrivers.stream()
                .filter(d -> d.getLatitude() != null && d.getLongitude() != null)
                .map(d -> new DriverWithDistance(d, calculateHaversineDistance(lat, lon, d.getLatitude(), d.getLongitude())))
                .filter(entry -> entry.distance() <= searchRadius)
                .sorted(Comparator.comparingDouble(DriverWithDistance::distance))
                .map(entry -> mapToDriverResponse(entry.driver()))
                .collect(Collectors.toList());
    }

    @Override
    public VehicleResponse addVehicle(Long userId, VehicleRequest request) {
        if (!driverRepository.existsById(userId)) {
            throw new ResourceNotFoundException("Driver not found with userId: " + userId);
        }

        long count = vehicleRepository.countByUserId(userId);
        if (count >= 5) {
            throw new BadRequestException("Driver cannot have more than 5 vehicles");
        }

        LocalDateTime now = LocalDateTime.now();
        Vehicle vehicle = Vehicle.builder()
                .userId(userId)
                .vehicleType(request.getVehicleType())
                .vehicleNumber(request.getVehicleNumber())
                .status(count == 0 ? VehicleStatus.ACTIVE : VehicleStatus.INACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Vehicle saved = vehicleRepository.save(vehicle);
        return mapToVehicleResponse(saved);
    }

    @Override
    public VehicleResponse getVehicleById(Long userId, Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        if (!vehicle.getUserId().equals(userId)) {
            throw new ForbiddenException("Vehicle does not belong to driver with id: " + userId);
        }

        return mapToVehicleResponse(vehicle);
    }

    @Override
    public List<VehicleResponse> getVehiclesByDriver(Long userId) {
        if (!driverRepository.existsById(userId)) {
            throw new ResourceNotFoundException("Driver not found with userId: " + userId);
        }

        return vehicleRepository.findByUserId(userId)
                .stream()
                .map(this::mapToVehicleResponse)
                .collect(Collectors.toList());
    }

    @Override
    public VehicleResponse updateVehicle(Long userId, Long vehicleId, VehicleRequest request) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        if (!vehicle.getUserId().equals(userId)) {
            throw new ForbiddenException("Vehicle does not belong to driver with id: " + userId);
        }

        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setVehicleNumber(request.getVehicleNumber());
        vehicle.setUpdatedAt(LocalDateTime.now());

        Vehicle saved = vehicleRepository.save(vehicle);
        return mapToVehicleResponse(saved);
    }

    @Override
    public void deleteVehicle(Long userId, Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        if (!vehicle.getUserId().equals(userId)) {
            throw new ForbiddenException("Vehicle does not belong to driver with id: " + userId);
        }

        vehicleRepository.delete(vehicle);
    }

    @Override
    public VehicleResponse activateVehicle(Long userId, Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        if (!vehicle.getUserId().equals(userId)) {
            throw new ForbiddenException("Vehicle does not belong to driver with id: " + userId);
        }

        Optional<Vehicle> activeVehicleOpt = vehicleRepository.findByUserIdAndStatus(userId, VehicleStatus.ACTIVE);
        if (activeVehicleOpt.isPresent()) {
            Vehicle prevActive = activeVehicleOpt.get();
            if (!prevActive.getId().equals(vehicleId)) {
                prevActive.setStatus(VehicleStatus.INACTIVE);
                prevActive.setUpdatedAt(LocalDateTime.now());
                vehicleRepository.save(prevActive);
            }
        }

        vehicle.setStatus(VehicleStatus.ACTIVE);
        vehicle.setUpdatedAt(LocalDateTime.now());

        Vehicle saved = vehicleRepository.save(vehicle);
        return mapToVehicleResponse(saved);
    }

    @Override
    public VehicleResponse deactivateVehicle(Long userId, Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        if (!vehicle.getUserId().equals(userId)) {
            throw new ForbiddenException("Vehicle does not belong to driver with id: " + userId);
        }

        vehicle.setStatus(VehicleStatus.INACTIVE);
        vehicle.setUpdatedAt(LocalDateTime.now());

        Vehicle saved = vehicleRepository.save(vehicle);
        return mapToVehicleResponse(saved);
    }

    @Override
    public DriverResponse acceptRide(Long userId, Long rideId) {
        Driver driver = driverRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with userId: " + userId));

        if (Boolean.FALSE.equals(driver.getAvailable())) {
            throw new BadRequestException("Driver is not available to accept rides");
        }

        if (rideId != null) {
            try {
                rideClient.assignDriver(rideId, userId);
            } catch (Exception e) {

            }
        }

        driver.setAvailable(false);
        driver.setUpdatedAt(LocalDateTime.now());

        Driver saved = driverRepository.save(driver);
        return mapToDriverResponse(saved);
    }

    @Override
    public DriverResponse rejectRide(Long userId, Long rideId) {
        Driver driver = driverRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with userId: " + userId));

        if (rideId != null) {
            try {
                rideClient.getRideById(rideId);
            } catch (Exception e) {

            }
        }

        driver.setUpdatedAt(LocalDateTime.now());

        Driver saved = driverRepository.save(driver);
        return mapToDriverResponse(saved);
    }

    @Override
    @io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker(name = "RideService", fallbackMethod = "driverRidesFallback")
    public List<com.klef.ms.sdp.dto.RideResponse> getDriverRides(Long driverId) {
        return rideClient.getRidesByDriverId(driverId);
    }

    public List<com.klef.ms.sdp.dto.RideResponse> driverRidesFallback(Long driverId, Throwable throwable) {
        System.out.println("================================");
        System.out.println("Ride Service is unavailable!");
        System.out.println("Circuit Breaker Fallback executed.");
        System.out.println("================================");
        return java.util.Collections.emptyList();
    }

    private void validateCoordinates(Double lat, Double lon) {
        if (lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) {
            throw new BadRequestException("Latitude must be between -90 and 90, and longitude between -180 and 180");
        }
    }

    private double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final double EARTH_RADIUS = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS * c;
    }

    private DriverResponse mapToDriverResponse(Driver driver) {
        return DriverResponse.builder()
                .userId(driver.getUserId())
                .available(driver.getAvailable())
                .latitude(driver.getLatitude())
                .longitude(driver.getLongitude())
                .lastLocationUpdate(driver.getLastLocationUpdate())
                .updatedAt(driver.getUpdatedAt())
                .build();
    }

    private VehicleResponse mapToVehicleResponse(Vehicle vehicle) {
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .userId(vehicle.getUserId())
                .vehicleType(vehicle.getVehicleType())
                .vehicleNumber(vehicle.getVehicleNumber())
                .status(vehicle.getStatus())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }
}
