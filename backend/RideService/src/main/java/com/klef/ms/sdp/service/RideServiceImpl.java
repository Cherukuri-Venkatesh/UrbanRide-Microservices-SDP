package com.klef.ms.sdp.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.client.UserClient;
import com.klef.ms.sdp.dto.RideRequest;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.entity.Ride;
import com.klef.ms.sdp.entity.RideStatus;
import com.klef.ms.sdp.entity.VehicleType;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.RideRepository;

import com.klef.ms.sdp.client.DriverClient;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RideServiceImpl implements RideService
{
    private final RideRepository repository;
    private final UserClient userClient;
    private final DriverClient driverClient;

    @Override
    public RideResponse createRide(RideRequest request)
    {
        if (request.getPickupLatitude() == null || request.getPickupLongitude() == null)
        {
            throw new IllegalArgumentException("Pickup coordinates are required");
        }
        if (request.getDestinationLatitude() == null || request.getDestinationLongitude() == null)
        {
            throw new IllegalArgumentException("Destination coordinates are required");
        }
        if (request.getVehicleType() == null)
        {
            throw new IllegalArgumentException("Vehicle type is required");
        }

        Long passengerId = request.getPassengerId();
        if (passengerId == null)
        {
            throw new IllegalArgumentException("Passenger ID is required");
        }

        try {
            userClient.getUserById(passengerId);
        } catch (Exception e) {

        }

        double distance = calculateDistance(
                request.getPickupLatitude(), request.getPickupLongitude(),
                request.getDestinationLatitude(), request.getDestinationLongitude()
        );

        int estimatedDuration = calculateEstimatedDuration(distance);
        double estimatedFare = calculateFare(request.getVehicleType(), distance);

        LocalDateTime now = LocalDateTime.now();

        Ride ride = Ride.builder()
                .passengerId(passengerId)
                .driverId(null)
                .pickupAddress(request.getPickupAddress())
                .pickupLatitude(request.getPickupLatitude())
                .pickupLongitude(request.getPickupLongitude())
                .destinationAddress(request.getDestinationAddress())
                .destinationLatitude(request.getDestinationLatitude())
                .destinationLongitude(request.getDestinationLongitude())
                .distance(distance)
                .estimatedDuration(estimatedDuration)
                .estimatedFare(estimatedFare)
                .finalFare(null)
                .vehicleType(request.getVehicleType())
                .status(RideStatus.BOOKED)
                .createdAt(now)
                .updatedAt(now)
                .startedAt(null)
                .completedAt(null)
                .build();

        Ride savedRide = repository.save(ride);
        return mapToResponse(savedRide);
    }

    @Override
    public RideResponse getRideById(Long id)
    {
        Ride ride = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + id));
        return mapToResponse(ride);
    }

    @Override
    public List<RideResponse> getRidesByPassengerId(Long passengerId)
    {
        return repository.findByPassengerId(passengerId)
                .stream()
                .sorted((r1, r2) -> {
                    if (r1.getCreatedAt() == null || r2.getCreatedAt() == null) return 0;
                    return r2.getCreatedAt().compareTo(r1.getCreatedAt());
                })
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<RideResponse> getRidesByDriverId(Long driverId)
    {
        return repository.findByDriverId(driverId)
                .stream()
                .sorted((r1, r2) -> {
                    if (r1.getCreatedAt() == null || r2.getCreatedAt() == null) return 0;
                    return r2.getCreatedAt().compareTo(r1.getCreatedAt());
                })
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<RideResponse> getAllRides()
    {
        return repository.findAll()
                .stream()
                .sorted((r1, r2) -> {
                    if (r1.getCreatedAt() == null || r2.getCreatedAt() == null) return 0;
                    return r2.getCreatedAt().compareTo(r1.getCreatedAt());
                })
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<RideResponse> getRidesByLocation(String pickup, String destination, String query)
    {
        List<Ride> list;
        if (query != null && !query.trim().isEmpty()) {
            list = repository.findByPickupAddressContainingIgnoreCaseOrDestinationAddressContainingIgnoreCase(query.trim(), query.trim());
        } else if (pickup != null && !pickup.trim().isEmpty() && destination != null && !destination.trim().isEmpty()) {
            list = repository.findByPickupAddressContainingIgnoreCaseOrDestinationAddressContainingIgnoreCase(pickup.trim(), destination.trim());
        } else if (pickup != null && !pickup.trim().isEmpty()) {
            list = repository.findByPickupAddressContainingIgnoreCase(pickup.trim());
        } else if (destination != null && !destination.trim().isEmpty()) {
            list = repository.findByDestinationAddressContainingIgnoreCase(destination.trim());
        } else {
            list = repository.findAll();
        }
        return list.stream()
                .sorted((r1, r2) -> {
                    if (r1.getCreatedAt() == null || r2.getCreatedAt() == null) return 0;
                    return r2.getCreatedAt().compareTo(r1.getCreatedAt());
                })
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public RideResponse updateRide(Long id, RideRequest request)
    {
        Ride ride = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + id));

        if (request.getPickupAddress() != null && !request.getPickupAddress().trim().isEmpty()) {
            ride.setPickupAddress(request.getPickupAddress());
        }
        if (request.getDestinationAddress() != null && !request.getDestinationAddress().trim().isEmpty()) {
            ride.setDestinationAddress(request.getDestinationAddress());
        }
        if (request.getPickupLatitude() != null) {
            ride.setPickupLatitude(request.getPickupLatitude());
        }
        if (request.getPickupLongitude() != null) {
            ride.setPickupLongitude(request.getPickupLongitude());
        }
        if (request.getDestinationLatitude() != null) {
            ride.setDestinationLatitude(request.getDestinationLatitude());
        }
        if (request.getDestinationLongitude() != null) {
            ride.setDestinationLongitude(request.getDestinationLongitude());
        }
        if (request.getVehicleType() != null) {
            ride.setVehicleType(request.getVehicleType());
        }
        if (ride.getPickupLatitude() != null && ride.getPickupLongitude() != null &&
            ride.getDestinationLatitude() != null && ride.getDestinationLongitude() != null) {
            double distance = calculateDistance(ride.getPickupLatitude(), ride.getPickupLongitude(),
                    ride.getDestinationLatitude(), ride.getDestinationLongitude());
            ride.setDistance(distance);
            ride.setEstimatedDuration(calculateEstimatedDuration(distance));
            ride.setEstimatedFare(calculateFare(ride.getVehicleType(), distance));
        }
        ride.setUpdatedAt(LocalDateTime.now());
        Ride saved = repository.save(ride);
        return mapToResponse(saved);
    }

    @Override
    public void deleteRide(Long id)
    {
        Ride ride = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + id));
        repository.delete(ride);
    }

    @Override
    public RideResponse assignDriver(Long id, Long driverId)
    {
        if (driverId == null)
        {
            throw new IllegalArgumentException("Driver ID must not be null");
        }

        Ride ride = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + id));

        if (ride.getStatus() != RideStatus.BOOKED)
        {
            throw new IllegalStateException("Driver can only be assigned to a BOOKED ride. Current status: " + ride.getStatus());
        }

        try {
            driverClient.getDriverById(driverId);
            driverClient.updateAvailability(driverId, new com.klef.ms.sdp.dto.DriverAvailabilityRequest(false));
        } catch (Exception e) {

        }

        ride.setDriverId(driverId);
        ride.setUpdatedAt(LocalDateTime.now());

        Ride updatedRide = repository.save(ride);
        return mapToResponse(updatedRide);
    }

    @Override
    public RideResponse updateRideStatus(Long id, RideStatus newStatus)
    {
        if (newStatus == null)
        {
            throw new IllegalArgumentException("Status must not be null");
        }

        Ride ride = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + id));

        RideStatus currentStatus = ride.getStatus();

        boolean isValidTransition = (currentStatus == RideStatus.BOOKED && (newStatus == RideStatus.IN_PROGRESS || newStatus == RideStatus.CANCELLED))
                || (currentStatus == RideStatus.IN_PROGRESS && newStatus == RideStatus.COMPLETED);

        if (!isValidTransition)
        {
            throw new IllegalStateException("Invalid status transition from " + currentStatus + " to " + newStatus);
        }

        LocalDateTime now = LocalDateTime.now();

        if (newStatus == RideStatus.IN_PROGRESS)
        {
            if (ride.getStartedAt() == null)
            {
                ride.setStartedAt(now);
            }
        }
        else if (newStatus == RideStatus.COMPLETED)
        {
            if (ride.getCompletedAt() == null)
            {
                ride.setCompletedAt(now);
            }
            if (ride.getFinalFare() == null)
            {
                ride.setFinalFare(ride.getEstimatedFare());
            }
            if (ride.getDriverId() != null) {
                try {
                    driverClient.updateAvailability(ride.getDriverId(), new com.klef.ms.sdp.dto.DriverAvailabilityRequest(true));
                } catch (Exception e) {

                }
            }
        }

        ride.setStatus(newStatus);
        ride.setUpdatedAt(now);

        Ride updatedRide = repository.save(ride);
        return mapToResponse(updatedRide);
    }

    @Override
    public RideResponse cancelRide(Long id)
    {
        Ride ride = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + id));

        if (ride.getStatus() == RideStatus.COMPLETED)
        {
            throw new IllegalStateException("Cannot cancel a completed ride");
        }
        if (ride.getStatus() == RideStatus.CANCELLED)
        {
            throw new IllegalStateException("Ride is already cancelled");
        }
        if (ride.getStatus() == RideStatus.IN_PROGRESS)
        {
            throw new IllegalStateException("Cannot cancel a ride that is already in progress");
        }

        if (ride.getDriverId() != null) {
            try {
                driverClient.updateAvailability(ride.getDriverId(), new com.klef.ms.sdp.dto.DriverAvailabilityRequest(true));
            } catch (Exception e) {

            }
        }

        ride.setStatus(RideStatus.CANCELLED);
        ride.setUpdatedAt(LocalDateTime.now());

        Ride updatedRide = repository.save(ride);
        return mapToResponse(updatedRide);
    }

    @Override
    public RideResponse completeRide(Long id)
    {
        Ride ride = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + id));

        if (ride.getStatus() == RideStatus.CANCELLED)
        {
            throw new IllegalStateException("Cannot complete a cancelled ride");
        }
        if (ride.getStatus() == RideStatus.COMPLETED)
        {
            throw new IllegalStateException("Ride is already completed");
        }
        if (ride.getStatus() == RideStatus.BOOKED)
        {
            throw new IllegalStateException("Cannot complete a ride that has not started yet");
        }

        LocalDateTime now = LocalDateTime.now();
        ride.setStatus(RideStatus.COMPLETED);
        ride.setCompletedAt(now);
        ride.setUpdatedAt(now);
        if (ride.getFinalFare() == null)
        {
            ride.setFinalFare(ride.getEstimatedFare());
        }

        if (ride.getDriverId() != null) {
            try {
                driverClient.updateAvailability(ride.getDriverId(), new com.klef.ms.sdp.dto.DriverAvailabilityRequest(true));
            } catch (Exception e) {

            }
        }

        Ride updatedRide = repository.save(ride);
        return mapToResponse(updatedRide);
    }

    @Override
    @io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker(name = "DriverService", fallbackMethod = "nearbyDriversFallback")
    public List<com.klef.ms.sdp.dto.DriverResponse> getNearbyDrivers(Double lat, Double lon, Double radius) {
        return driverClient.getNearbyDrivers(lat, lon, radius);
    }

    public List<com.klef.ms.sdp.dto.DriverResponse> nearbyDriversFallback(Double lat, Double lon, Double radius, Throwable throwable) {
        System.out.println("================================");
        System.out.println("Driver Service is unavailable!");
        System.out.println("Circuit Breaker Fallback executed.");
        System.out.println("================================");
        return java.util.Collections.emptyList();
    }

    @Override
    @io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker(name = "DriverService", fallbackMethod = "driverDetailsFallback")
    public com.klef.ms.sdp.dto.DriverResponse getDriverDetails(Long driverId) {
        return driverClient.getDriverById(driverId);
    }

    public com.klef.ms.sdp.dto.DriverResponse driverDetailsFallback(Long driverId, Throwable throwable) {
        System.out.println("================================");
        System.out.println("Driver Service is unavailable!");
        System.out.println("Circuit Breaker Fallback executed.");
        System.out.println("================================");
        return com.klef.ms.sdp.dto.DriverResponse.builder()
                .userId(driverId)
                .available(false)
                .latitude(0.0)
                .longitude(0.0)
                .build();
    }

    @Override
    @io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker(name = "UserService", fallbackMethod = "passengerDetailsFallback")
    public com.klef.ms.sdp.dto.UserResponse getPassengerDetails(Long passengerId) {
        return userClient.getUserById(passengerId);
    }

    public com.klef.ms.sdp.dto.UserResponse passengerDetailsFallback(Long passengerId, Throwable throwable) {
        System.out.println("================================");
        System.out.println("User Service is unavailable!");
        System.out.println("Circuit Breaker Fallback executed.");
        System.out.println("================================");
        return com.klef.ms.sdp.dto.UserResponse.builder()
                .id(passengerId)
                .name("Unavailable (Fallback)")
                .email("unavailable@urbanride.local")
                .role("PASSENGER")
                .build();
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2)
    {
        final int R = 6371;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = R * c;

        if (distance < 0.1)
        {
            distance = 1.0;
        }
        return Math.round(distance * 100.0) / 100.0;
    }

    private int calculateEstimatedDuration(double distanceKm)
    {
        int minutes = (int) Math.round(distanceKm * 2.5) + 3;
        return Math.max(5, minutes);
    }

    private double calculateFare(VehicleType vehicleType, double distance)
    {
        double baseFare;
        double perKmRate;

        switch (vehicleType)
        {
            case BIKE ->
            {
                baseFare = 20.0;
                perKmRate = 8.0;
            }
            case AUTO ->
            {
                baseFare = 30.0;
                perKmRate = 12.0;
            }
            case CAB ->
            {
                baseFare = 50.0;
                perKmRate = 18.0;
            }
            case CAB_PREMIUM ->
            {
                baseFare = 70.0;
                perKmRate = 25.0;
            }
            default -> throw new IllegalArgumentException("Unsupported vehicle type: " + vehicleType);
        }

        double fare = baseFare + (distance * perKmRate);
        return Math.round(fare * 100.0) / 100.0;
    }

    private RideResponse mapToResponse(Ride ride)
    {
        return RideResponse.builder()
                .id(ride.getId())
                .passengerId(ride.getPassengerId())
                .driverId(ride.getDriverId())
                .pickupAddress(ride.getPickupAddress())
                .pickupLatitude(ride.getPickupLatitude())
                .pickupLongitude(ride.getPickupLongitude())
                .destinationAddress(ride.getDestinationAddress())
                .destinationLatitude(ride.getDestinationLatitude())
                .destinationLongitude(ride.getDestinationLongitude())
                .distance(ride.getDistance())
                .estimatedDuration(ride.getEstimatedDuration())
                .estimatedFare(ride.getEstimatedFare())
                .finalFare(ride.getFinalFare())
                .vehicleType(ride.getVehicleType())
                .status(ride.getStatus())
                .createdAt(ride.getCreatedAt())
                .updatedAt(ride.getUpdatedAt())
                .startedAt(ride.getStartedAt())
                .completedAt(ride.getCompletedAt())
                .build();
    }
}
