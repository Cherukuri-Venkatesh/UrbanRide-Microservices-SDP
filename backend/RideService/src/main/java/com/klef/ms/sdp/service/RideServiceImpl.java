package com.klef.ms.sdp.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.RideRequest;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.entity.Ride;
import com.klef.ms.sdp.entity.RideStatus;
import com.klef.ms.sdp.entity.VehicleType;
import com.klef.ms.sdp.exception.AccessDeniedException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.RideRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RideServiceImpl implements RideService 
{
    private final RideRepository repository;

    // =========================================================================
    // Phase 2 JWT Integration Points
    // Extracts authenticated details from SecurityContext populated by JwtFilter
    // =========================================================================
    protected Long getAuthenticatedUserId() 
    {
        org.springframework.security.core.Authentication auth =
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof com.klef.ms.sdp.security.UserPrincipal principal) 
        {
            return principal.getUserId();
        }
        return null;
    }

    protected String getAuthenticatedRole() 
    {
        org.springframework.security.core.Authentication auth =
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof com.klef.ms.sdp.security.UserPrincipal principal) 
        {
            return principal.getRole();
        }
        return null;
    }

    // =========================================================================
    // Core Business Operations
    // =========================================================================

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

        Long authUserId = getAuthenticatedUserId();
        String authRole = getAuthenticatedRole();

        if (authRole != null && !"PASSENGER".equalsIgnoreCase(authRole)) 
        {
            throw new AccessDeniedException("Only passengers can create rides");
        }

        if (authUserId == null) 
        {
            throw new AccessDeniedException("Authenticated user ID not found in token");
        }

        Long passengerId = authUserId;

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

        Long authUserId = getAuthenticatedUserId();
        String authRole = getAuthenticatedRole();

        if (authRole != null) 
        {
            if ("PASSENGER".equalsIgnoreCase(authRole)) 
            {
                if (authUserId != null && !ride.getPassengerId().equals(authUserId)) 
                {
                    throw new AccessDeniedException("Passengers can only view their own rides");
                }
            } 
            else if ("DRIVER".equalsIgnoreCase(authRole)) 
            {
                if (authUserId != null && (ride.getDriverId() == null || !ride.getDriverId().equals(authUserId))) 
                {
                    throw new AccessDeniedException("Drivers can only view their assigned rides");
                }
            } 
            else if (!"ADMIN".equalsIgnoreCase(authRole)) 
            {
                throw new AccessDeniedException("Unauthorized access");
            }
        }

        return mapToResponse(ride);
    }

    @Override
    public List<RideResponse> getRidesByPassengerId(Long passengerId) 
    {
        Long authUserId = getAuthenticatedUserId();
        String authRole = getAuthenticatedRole();

        if (authRole != null) 
        {
            if ("PASSENGER".equalsIgnoreCase(authRole)) 
            {
                if (authUserId != null && !authUserId.equals(passengerId)) 
                {
                    throw new AccessDeniedException("Passengers can only view their own ride history");
                }
            } 
            else if ("DRIVER".equalsIgnoreCase(authRole)) 
            {
                throw new AccessDeniedException("Drivers cannot view passenger ride history");
            } 
            else if (!"ADMIN".equalsIgnoreCase(authRole)) 
            {
                throw new AccessDeniedException("Unauthorized access");
            }
        }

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
    public List<RideResponse> getAllRides() 
    {
        String authRole = getAuthenticatedRole();

        if (authRole != null && !"ADMIN".equalsIgnoreCase(authRole)) 
        {
            throw new AccessDeniedException("Only admins can view all rides");
        }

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
    public RideResponse assignDriver(Long id, Long driverId) 
    {
        if (driverId == null) 
        {
            throw new IllegalArgumentException("Driver ID must not be null");
        }

        Ride ride = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + id));

        String authRole = getAuthenticatedRole();
        Long authUserId = getAuthenticatedUserId();

        if (authRole != null) 
        {
            if ("PASSENGER".equalsIgnoreCase(authRole)) 
            {
                throw new AccessDeniedException("Passengers cannot assign drivers");
            }
            if ("DRIVER".equalsIgnoreCase(authRole)) 
            {
                throw new AccessDeniedException("Drivers cannot assign themselves to rides");
            }
        }

        if (ride.getStatus() != RideStatus.BOOKED) 
        {
            throw new IllegalStateException("Driver can only be assigned to a BOOKED ride. Current status: " + ride.getStatus());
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

        String authRole = getAuthenticatedRole();
        Long authUserId = getAuthenticatedUserId();

        if (authRole != null) 
        {
            if ("PASSENGER".equalsIgnoreCase(authRole)) 
            {
                throw new AccessDeniedException("Passengers cannot use generic status update");
            }
            if ("DRIVER".equalsIgnoreCase(authRole)) 
            {
                if (authUserId != null && (ride.getDriverId() == null || !ride.getDriverId().equals(authUserId))) 
                {
                    throw new AccessDeniedException("Drivers can only update status for their assigned rides");
                }
            }
        }

        RideStatus currentStatus = ride.getStatus();

        // Valid core transitions:
        // BOOKED -> IN_PROGRESS
        // BOOKED -> CANCELLED
        // IN_PROGRESS -> COMPLETED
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

        String authRole = getAuthenticatedRole();
        Long authUserId = getAuthenticatedUserId();

        if (authRole != null) 
        {
            if ("PASSENGER".equalsIgnoreCase(authRole)) 
            {
                if (authUserId != null && !ride.getPassengerId().equals(authUserId)) 
                {
                    throw new AccessDeniedException("Passengers can only cancel their own rides");
                }
            } 
            else if ("DRIVER".equalsIgnoreCase(authRole)) 
            {
                if (authUserId != null && (ride.getDriverId() == null || !ride.getDriverId().equals(authUserId))) 
                {
                    throw new AccessDeniedException("Drivers can only cancel their assigned rides");
                }
            }
        }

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

        String authRole = getAuthenticatedRole();
        Long authUserId = getAuthenticatedUserId();

        if (authRole != null) 
        {
            if ("PASSENGER".equalsIgnoreCase(authRole)) 
            {
                throw new AccessDeniedException("Passengers cannot complete rides");
            }
            if ("DRIVER".equalsIgnoreCase(authRole)) 
            {
                if (authUserId != null && (ride.getDriverId() == null || !ride.getDriverId().equals(authUserId))) 
                {
                    throw new AccessDeniedException("Drivers can only complete their assigned rides");
                }
            }
        }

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

        Ride updatedRide = repository.save(ride);
        return mapToResponse(updatedRide);
    }

    // =========================================================================
    // Helper & Calculation Methods
    // =========================================================================

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) 
    {
        final int R = 6371; // Earth's radius in kilometers
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = R * c;

        if (distance < 0.1) 
        {
            distance = 1.0; // minimum distance
        }
        return Math.round(distance * 100.0) / 100.0;
    }

    private int calculateEstimatedDuration(double distanceKm) 
    {
        // Urban estimate: ~25-30 km/h average speed (approx. 2.5 min/km + 3 min buffer)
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
