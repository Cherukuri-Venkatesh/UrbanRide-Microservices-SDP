package com.klef.ms.sdp.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.klef.ms.sdp.dto.RideRequest;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.entity.Ride;
import com.klef.ms.sdp.entity.RideStatus;
import com.klef.ms.sdp.entity.VehicleType;
import com.klef.ms.sdp.exception.AccessDeniedException;
import com.klef.ms.sdp.repository.RideRepository;
import com.klef.ms.sdp.service.RideServiceImpl;

@ExtendWith(MockitoExtension.class)
public class RideSecurityUnitTest 
{
    private static final String SECRET = "mysecretkeymysecretkeymysecretkeymysecretkey123";
    private JwtTokenValidator jwtValidator;

    @Mock
    private RideRepository repository;

    @InjectMocks
    private RideServiceImpl rideService;

    @BeforeEach
    void setUp() 
    {
        jwtValidator = new JwtTokenValidator(SECRET, new ObjectMapper());
        SecurityContextHolder.clearContext();
    }

    private void authenticate(Long userId, String role) 
    {
        UserPrincipal principal = new UserPrincipal(userId, "user" + userId + "@example.com", role);
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private String createJwt(Long userId, String role, long expOffsetSec, String secret) throws Exception 
    {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        long exp = (System.currentTimeMillis() / 1000) + expOffsetSec;
        String payload = String.format("{\"sub\":\"user%d@example.com\",\"userId\":%d,\"role\":\"%s\",\"exp\":%d}",
                userId, userId, role, exp);
        String payloadB64 = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));

        Mac mac = Mac.getInstance("HmacSHA256");
        byte[] keyBytes;
        try 
        {
            keyBytes = Base64.getDecoder().decode(secret);
        } 
        catch (Exception e) 
        {
            keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        }
        mac.init(new SecretKeySpec(keyBytes, "HmacSHA256"));
        byte[] sig = mac.doFinal((header + "." + payloadB64).getBytes(StandardCharsets.UTF_8));
        String sigB64 = Base64.getUrlEncoder().withoutPadding().encodeToString(sig);

        return header + "." + payloadB64 + "." + sigB64;
    }

    // -------------------------------------------------------------------------
    // 1-3. JWT Validator Tests
    // -------------------------------------------------------------------------

    @Test
    void testValidJwtValidationAndExtraction() throws Exception 
    {
        String token = createJwt(201L, "PASSENGER", 3600, SECRET);
        assertTrue(jwtValidator.validateToken(token));
        assertEquals(201L, jwtValidator.extractUserId(token));
        assertEquals("PASSENGER", jwtValidator.extractRole(token));
    }

    @Test
    void testInvalidSignatureRejected() throws Exception 
    {
        String token = createJwt(201L, "PASSENGER", 3600, "wrongsecretwrongsecretwrongsecretwrongsecret123");
        assertFalse(jwtValidator.validateToken(token));
    }

    @Test
    void testExpiredJwtRejected() throws Exception 
    {
        String token = createJwt(201L, "PASSENGER", -3600, SECRET);
        assertFalse(jwtValidator.validateToken(token));
    }

    // -------------------------------------------------------------------------
    // 4-6. Create Ride Tests
    // -------------------------------------------------------------------------

    @Test
    void testPassengerCanCreateRide() 
    {
        authenticate(201L, "PASSENGER");

        RideRequest request = RideRequest.builder()
                .pickupAddress("A")
                .pickupLatitude(12.9716)
                .pickupLongitude(77.5946)
                .destinationAddress("B")
                .destinationLatitude(12.9352)
                .destinationLongitude(77.6245)
                .vehicleType(VehicleType.CAB)
                .build();

        when(repository.save(any(Ride.class))).thenAnswer(invocation -> {
            Ride r = invocation.getArgument(0);
            r.setId(1L);
            return r;
        });

        RideResponse response = rideService.createRide(request);
        assertNotNull(response);
        assertEquals(201L, response.getPassengerId());
        assertEquals(RideStatus.BOOKED, response.getStatus());
    }

    @Test
    void testDriverCannotCreateRide() 
    {
        authenticate(101L, "DRIVER");

        RideRequest request = RideRequest.builder()
                .pickupAddress("A")
                .pickupLatitude(12.9716)
                .pickupLongitude(77.5946)
                .destinationAddress("B")
                .destinationLatitude(12.9352)
                .destinationLongitude(77.6245)
                .vehicleType(VehicleType.CAB)
                .build();

        assertThrows(AccessDeniedException.class, () -> rideService.createRide(request));
    }

    @Test
    void testAdminCannotCreatePassengerRide() 
    {
        authenticate(1L, "ADMIN");

        RideRequest request = RideRequest.builder()
                .pickupAddress("A")
                .pickupLatitude(12.9716)
                .pickupLongitude(77.5946)
                .destinationAddress("B")
                .destinationLatitude(12.9352)
                .destinationLongitude(77.6245)
                .vehicleType(VehicleType.CAB)
                .build();

        assertThrows(AccessDeniedException.class, () -> rideService.createRide(request));
    }

    // -------------------------------------------------------------------------
    // 7-11. View Ride Tests
    // -------------------------------------------------------------------------

    @Test
    void testPassengerCanViewOwnRide() 
    {
        authenticate(201L, "PASSENGER");
        Ride ride = Ride.builder().id(10L).passengerId(201L).status(RideStatus.BOOKED).build();
        when(repository.findById(10L)).thenReturn(Optional.of(ride));

        RideResponse response = rideService.getRideById(10L);
        assertNotNull(response);
        assertEquals(201L, response.getPassengerId());
    }

    @Test
    void testPassengerCannotViewAnotherPassengerRide() 
    {
        authenticate(201L, "PASSENGER");
        Ride ride = Ride.builder().id(10L).passengerId(305L).status(RideStatus.BOOKED).build();
        when(repository.findById(10L)).thenReturn(Optional.of(ride));

        assertThrows(AccessDeniedException.class, () -> rideService.getRideById(10L));
    }

    @Test
    void testDriverCanViewAssignedRide() 
    {
        authenticate(101L, "DRIVER");
        Ride ride = Ride.builder().id(10L).passengerId(201L).driverId(101L).status(RideStatus.BOOKED).build();
        when(repository.findById(10L)).thenReturn(Optional.of(ride));

        RideResponse response = rideService.getRideById(10L);
        assertNotNull(response);
        assertEquals(101L, response.getDriverId());
    }

    @Test
    void testDriverCannotViewAnotherDriverRide() 
    {
        authenticate(101L, "DRIVER");
        Ride ride = Ride.builder().id(10L).passengerId(201L).driverId(202L).status(RideStatus.BOOKED).build();
        when(repository.findById(10L)).thenReturn(Optional.of(ride));

        assertThrows(AccessDeniedException.class, () -> rideService.getRideById(10L));
    }

    @Test
    void testAdminCanViewAnyRide() 
    {
        authenticate(1L, "ADMIN");
        Ride ride = Ride.builder().id(10L).passengerId(201L).driverId(101L).status(RideStatus.BOOKED).build();
        when(repository.findById(10L)).thenReturn(Optional.of(ride));

        RideResponse response = rideService.getRideById(10L);
        assertNotNull(response);
    }

    // -------------------------------------------------------------------------
    // 12-16. Cancel & Complete Tests
    // -------------------------------------------------------------------------

    @Test
    void testPassengerCanCancelOwnRide() 
    {
        authenticate(201L, "PASSENGER");
        Ride ride = Ride.builder().id(10L).passengerId(201L).status(RideStatus.BOOKED).build();
        when(repository.findById(10L)).thenReturn(Optional.of(ride));
        when(repository.save(any(Ride.class))).thenAnswer(i -> i.getArgument(0));

        RideResponse response = rideService.cancelRide(10L);
        assertEquals(RideStatus.CANCELLED, response.getStatus());
    }

    @Test
    void testPassengerCannotCancelAnotherPassengerRide() 
    {
        authenticate(201L, "PASSENGER");
        Ride ride = Ride.builder().id(10L).passengerId(305L).status(RideStatus.BOOKED).build();
        when(repository.findById(10L)).thenReturn(Optional.of(ride));

        assertThrows(AccessDeniedException.class, () -> rideService.cancelRide(10L));
    }

    @Test
    void testDriverCanCompleteAssignedRide() 
    {
        authenticate(101L, "DRIVER");
        Ride ride = Ride.builder()
                .id(10L)
                .passengerId(201L)
                .driverId(101L)
                .status(RideStatus.IN_PROGRESS)
                .estimatedFare(150.0)
                .startedAt(LocalDateTime.now())
                .build();
        when(repository.findById(10L)).thenReturn(Optional.of(ride));
        when(repository.save(any(Ride.class))).thenAnswer(i -> i.getArgument(0));

        RideResponse response = rideService.completeRide(10L);
        assertEquals(RideStatus.COMPLETED, response.getStatus());
        assertEquals(150.0, response.getFinalFare());
    }

    @Test
    void testDriverCannotCompleteAnotherDriverRide() 
    {
        authenticate(101L, "DRIVER");
        Ride ride = Ride.builder().id(10L).passengerId(201L).driverId(202L).status(RideStatus.IN_PROGRESS).build();
        when(repository.findById(10L)).thenReturn(Optional.of(ride));

        assertThrows(AccessDeniedException.class, () -> rideService.completeRide(10L));
    }

    @Test
    void testPassengerCannotCompleteRide() 
    {
        authenticate(201L, "PASSENGER");
        Ride ride = Ride.builder().id(10L).passengerId(201L).driverId(101L).status(RideStatus.IN_PROGRESS).build();
        when(repository.findById(10L)).thenReturn(Optional.of(ride));

        assertThrows(AccessDeniedException.class, () -> rideService.completeRide(10L));
    }

    // -------------------------------------------------------------------------
    // 17-21. Admin & Assignment Rules
    // -------------------------------------------------------------------------

    @Test
    void testAdminCanViewAllRides() 
    {
        authenticate(1L, "ADMIN");
        when(repository.findAll()).thenReturn(java.util.List.of());

        assertNotNull(rideService.getAllRides());
    }

    @Test
    void testPassengerCannotViewAllRides() 
    {
        authenticate(201L, "PASSENGER");
        assertThrows(AccessDeniedException.class, () -> rideService.getAllRides());
    }

    @Test
    void testDriverCannotViewAllRides() 
    {
        authenticate(101L, "DRIVER");
        assertThrows(AccessDeniedException.class, () -> rideService.getAllRides());
    }

    @Test
    void testDriverCannotAssignThemselves() 
    {
        authenticate(101L, "DRIVER");
        Ride ride = Ride.builder().id(10L).passengerId(201L).status(RideStatus.BOOKED).build();
        when(repository.findById(10L)).thenReturn(Optional.of(ride));

        assertThrows(AccessDeniedException.class, () -> rideService.assignDriver(10L, 101L));
    }

    @Test
    void testAdminCanAssignDriver() 
    {
        authenticate(1L, "ADMIN");
        Ride ride = Ride.builder().id(10L).passengerId(201L).status(RideStatus.BOOKED).build();
        when(repository.findById(10L)).thenReturn(Optional.of(ride));
        when(repository.save(any(Ride.class))).thenAnswer(i -> i.getArgument(0));

        RideResponse response = rideService.assignDriver(10L, 101L);
        assertEquals(101L, response.getDriverId());
    }
}
