package com.klef.ms.sdp.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.klef.ms.sdp.controller.DriverController;
import com.klef.ms.sdp.dto.DriverAvailabilityRequest;
import com.klef.ms.sdp.dto.DriverLocationRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.dto.VehicleRequest;
import com.klef.ms.sdp.dto.VehicleResponse;
import com.klef.ms.sdp.entity.VehicleStatus;
import com.klef.ms.sdp.entity.VehicleType;
import com.klef.ms.sdp.exception.GlobalExceptionHandler;
import com.klef.ms.sdp.service.DriverService;

@ExtendWith(MockitoExtension.class)
class DriverServiceSecurityTest {

    @Mock
    private DriverService driverService;

    @InjectMocks
    private DriverController driverController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private static final String SECRET = "mysecretkeymysecretkeymysecretkeymysecretkey123";

    private String driverToken205;
    private String driverToken301;
    private String passengerToken101;
    private String adminToken1;
    private String expiredToken;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(SECRET, objectMapper);

        mockMvc = MockMvcBuilders.standaloneSetup(driverController)
                .addFilters(filter)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();

        driverToken205 = generateTokenForTest(205L, "DRIVER", 3600000);
        driverToken301 = generateTokenForTest(301L, "DRIVER", 3600000);
        passengerToken101 = generateTokenForTest(101L, "PASSENGER", 3600000);
        adminToken1 = generateTokenForTest(1L, "ADMIN", 3600000);
        expiredToken = generateTokenForTest(205L, "DRIVER", -3600000);
    }

    private String generateTokenForTest(Long userId, String role, long expirationMillis) {
        try {
            String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
            long nowSec = System.currentTimeMillis() / 1000;
            long expSec = nowSec + (expirationMillis / 1000);

            // UserService sends email in 'sub' and numeric id in 'userId'
            String payloadJson = String.format("{\"sub\":\"user%d@example.com\",\"userId\":%d,\"role\":\"%s\",\"iat\":%d,\"exp\":%d}",
                    userId, userId, role, nowSec, expSec);

            String encodedHeader = Base64.getUrlEncoder().withoutPadding().encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));
            String encodedPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));

            String content = encodedHeader + "." + encodedPayload;
            Mac mac = Mac.getInstance("HmacSHA256");
            byte[] keyBytes;
            try {
                keyBytes = Base64.getDecoder().decode(SECRET);
            } catch (IllegalArgumentException ex) {
                keyBytes = SECRET.getBytes(StandardCharsets.UTF_8);
            }
            mac.init(new SecretKeySpec(keyBytes, "HmacSHA256"));
            byte[] signature = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
            String encodedSignature = Base64.getUrlEncoder().withoutPadding().encodeToString(signature);

            return content + "." + encodedSignature;
        } catch (Exception ex) {
            throw new RuntimeException("Failed to generate test token", ex);
        }
    }

    // 1. No JWT -> 401 Unauthorized
    @Test
    void testNoJwt_Returns401() throws Exception {
        mockMvc.perform(get("/api/drivers/205"))
                .andExpect(status().isUnauthorized());
    }

    // 2. Invalid JWT -> 401 Unauthorized
    @Test
    void testInvalidJwt_Returns401() throws Exception {
        mockMvc.perform(get("/api/drivers/205")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());
    }

    // 3. Expired JWT -> 401 Unauthorized
    @Test
    void testExpiredJwt_Returns401() throws Exception {
        mockMvc.perform(get("/api/drivers/205")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }

    // 4. DRIVER can access own Driver record (200 OK)
    @Test
    void testDriverAccessOwnRecord_Returns200() throws Exception {
        when(driverService.getDriverById(205L)).thenReturn(
                DriverResponse.builder().userId(205L).available(true).latitude(12.0).longitude(77.0).build()
        );

        mockMvc.perform(get("/api/drivers/205")
                        .header("Authorization", "Bearer " + driverToken205))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(205));
    }

    // 5. DRIVER cannot access another Driver record (403 Forbidden)
    @Test
    void testDriverAccessAnotherRecord_Returns403() throws Exception {
        mockMvc.perform(get("/api/drivers/301")
                        .header("Authorization", "Bearer " + driverToken205))
                .andExpect(status().isForbidden());
    }

    // 6. PASSENGER cannot access Driver operations (403 Forbidden)
    @Test
    void testPassengerAccessDriverRecord_Returns403() throws Exception {
        mockMvc.perform(get("/api/drivers/205")
                        .header("Authorization", "Bearer " + passengerToken101))
                .andExpect(status().isForbidden());
    }

    // 7. ADMIN can access allowed Driver operations (200 OK)
    @Test
    void testAdminAccessAnyDriverRecord_Returns200() throws Exception {
        when(driverService.getDriverById(205L)).thenReturn(
                DriverResponse.builder().userId(205L).available(true).build()
        );

        mockMvc.perform(get("/api/drivers/205")
                        .header("Authorization", "Bearer " + adminToken1))
                .andExpect(status().isOk());
    }

    // Driver creation: DRIVER allowed, identity taken from JWT
    @Test
    void testDriverCreateRecord_Returns201() throws Exception {
        when(driverService.createDriver(205L)).thenReturn(
                DriverResponse.builder().userId(205L).available(false).latitude(0.0).longitude(0.0).build()
        );

        mockMvc.perform(post("/api/drivers")
                        .header("Authorization", "Bearer " + driverToken205))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(205));
    }

    @Test
    void testPassengerCreateDriverRecord_Returns403() throws Exception {
        mockMvc.perform(post("/api/drivers")
                        .header("Authorization", "Bearer " + passengerToken101))
                .andExpect(status().isForbidden());
    }

    // 8. DRIVER can update own availability (200 OK)
    @Test
    void testDriverUpdateOwnAvailability_Returns200() throws Exception {
        DriverAvailabilityRequest req = new DriverAvailabilityRequest(true);
        when(driverService.updateAvailability(eq(205L), any())).thenReturn(
                DriverResponse.builder().userId(205L).available(true).build()
        );

        mockMvc.perform(put("/api/drivers/205/availability")
                        .header("Authorization", "Bearer " + driverToken205)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    // 9. DRIVER cannot update another driver's availability (403 Forbidden)
    @Test
    void testDriverUpdateAnotherAvailability_Returns403() throws Exception {
        DriverAvailabilityRequest req = new DriverAvailabilityRequest(true);

        mockMvc.perform(put("/api/drivers/301/availability")
                        .header("Authorization", "Bearer " + driverToken205)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    // 10. DRIVER can update own location (200 OK)
    @Test
    void testDriverUpdateOwnLocation_Returns200() throws Exception {
        DriverLocationRequest req = new DriverLocationRequest(12.9716, 77.5946);
        when(driverService.updateLocation(eq(205L), any())).thenReturn(
                DriverResponse.builder().userId(205L).latitude(12.9716).longitude(77.5946).build()
        );

        mockMvc.perform(put("/api/drivers/205/location")
                        .header("Authorization", "Bearer " + driverToken205)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    // 11. DRIVER cannot update another driver's location (403 Forbidden)
    @Test
    void testDriverUpdateAnotherLocation_Returns403() throws Exception {
        DriverLocationRequest req = new DriverLocationRequest(12.9716, 77.5946);

        mockMvc.perform(put("/api/drivers/301/location")
                        .header("Authorization", "Bearer " + driverToken205)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    // 12. DRIVER can access own vehicles (200 OK)
    @Test
    void testDriverGetOwnVehicles_Returns200() throws Exception {
        when(driverService.getVehiclesByDriver(205L)).thenReturn(List.of(
                VehicleResponse.builder().id(1L).userId(205L).vehicleType(VehicleType.CAB).build()
        ));

        mockMvc.perform(get("/api/drivers/205/vehicles")
                        .header("Authorization", "Bearer " + driverToken205))
                .andExpect(status().isOk());
    }

    // 13. DRIVER cannot access another driver's vehicles (403 Forbidden)
    @Test
    void testDriverGetAnotherVehicles_Returns403() throws Exception {
        mockMvc.perform(get("/api/drivers/301/vehicles")
                        .header("Authorization", "Bearer " + driverToken205))
                .andExpect(status().isForbidden());
    }

    // 14. DRIVER can update own vehicle (200 OK)
    @Test
    void testDriverUpdateOwnVehicle_Returns200() throws Exception {
        VehicleRequest req = new VehicleRequest(VehicleType.CAB, "KA01AB1234");
        when(driverService.updateVehicle(eq(205L), eq(10L), any())).thenReturn(
                VehicleResponse.builder().id(10L).userId(205L).vehicleType(VehicleType.CAB).build()
        );

        mockMvc.perform(put("/api/drivers/205/vehicles/10")
                        .header("Authorization", "Bearer " + driverToken205)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    // 15. DRIVER cannot update another driver's vehicle (403 Forbidden)
    @Test
    void testDriverUpdateAnotherDriverVehicle_Returns403() throws Exception {
        VehicleRequest req = new VehicleRequest(VehicleType.CAB, "KA01AB1234");

        mockMvc.perform(put("/api/drivers/301/vehicles/10")
                        .header("Authorization", "Bearer " + driverToken205)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    // 16. DRIVER can activate own vehicle (200 OK)
    @Test
    void testDriverActivateOwnVehicle_Returns200() throws Exception {
        when(driverService.activateVehicle(205L, 10L)).thenReturn(
                VehicleResponse.builder().id(10L).userId(205L).status(VehicleStatus.ACTIVE).build()
        );

        mockMvc.perform(put("/api/drivers/205/vehicles/10/activate")
                        .header("Authorization", "Bearer " + driverToken205))
                .andExpect(status().isOk());
    }

    // 17. DRIVER cannot activate another driver's vehicle (403 Forbidden)
    @Test
    void testDriverActivateAnotherDriverVehicle_Returns403() throws Exception {
        mockMvc.perform(put("/api/drivers/301/vehicles/10/activate")
                        .header("Authorization", "Bearer " + driverToken205))
                .andExpect(status().isForbidden());
    }

    // 18. DRIVER can deactivate own vehicle (200 OK)
    @Test
    void testDriverDeactivateOwnVehicle_Returns200() throws Exception {
        when(driverService.deactivateVehicle(205L, 10L)).thenReturn(
                VehicleResponse.builder().id(10L).userId(205L).status(VehicleStatus.INACTIVE).build()
        );

        mockMvc.perform(put("/api/drivers/205/vehicles/10/deactivate")
                        .header("Authorization", "Bearer " + driverToken205))
                .andExpect(status().isOk());
    }

    // 19. DRIVER can accept own driver-side ride request (200 OK)
    @Test
    void testDriverAcceptOwnRide_Returns200() throws Exception {
        when(driverService.acceptRide(205L, 501L)).thenReturn(
                DriverResponse.builder().userId(205L).available(false).build()
        );

        mockMvc.perform(put("/api/drivers/205/accept?rideId=501")
                        .header("Authorization", "Bearer " + driverToken205))
                .andExpect(status().isOk());
    }

    // 20. DRIVER can reject own driver-side ride request (200 OK)
    @Test
    void testDriverRejectOwnRide_Returns200() throws Exception {
        when(driverService.rejectRide(205L, 501L)).thenReturn(
                DriverResponse.builder().userId(205L).available(true).build()
        );

        mockMvc.perform(put("/api/drivers/205/reject?rideId=501")
                        .header("Authorization", "Bearer " + driverToken205))
                .andExpect(status().isOk());
    }

    // 21. PASSENGER cannot accept/reject driver operations (403 Forbidden)
    @Test
    void testPassengerAcceptRide_Returns403() throws Exception {
        mockMvc.perform(put("/api/drivers/205/accept?rideId=501")
                        .header("Authorization", "Bearer " + passengerToken101))
                .andExpect(status().isForbidden());
    }

    // Nearby drivers: Dispatch/ADMIN only
    @Test
    void testAdminGetNearbyDrivers_Returns200() throws Exception {
        when(driverService.getNearbyDrivers(12.0, 77.0, 10.0)).thenReturn(List.of());

        mockMvc.perform(get("/api/drivers/nearby?lat=12.0&lon=77.0&radius=10.0")
                        .header("Authorization", "Bearer " + adminToken1))
                .andExpect(status().isOk());
    }

    @Test
    void testPassengerGetNearbyDrivers_Returns403() throws Exception {
        mockMvc.perform(get("/api/drivers/nearby?lat=12.0&lon=77.0")
                        .header("Authorization", "Bearer " + passengerToken101))
                .andExpect(status().isForbidden());
    }

    @Test
    void testDriverGetNearbyDrivers_Returns403() throws Exception {
        mockMvc.perform(get("/api/drivers/nearby?lat=12.0&lon=77.0")
                        .header("Authorization", "Bearer " + driverToken205))
                .andExpect(status().isForbidden());
    }
}
