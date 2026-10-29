package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.dto.UserLoginRequest;
import com.klef.ms.sdp.dto.UserRegistrationRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.dto.UserUpdateRequest;
import com.klef.ms.sdp.entity.UserRole;

public class UserDtoTest {

    @BeforeEach
    void setUp() {
        System.out.println("*** Setting Up User DTO Test ***");
    }

    @Test
    void testcase1_UserRegistrationRequest() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setName("Alex Johnson");
        request.setEmail("alex@urbanride.local");
        request.setPhone("9876543210");
        request.setPassword("SecurePass123!");
        request.setRole(UserRole.PASSENGER);

        assertNotNull(request);
        assertEquals("Alex Johnson", request.getName());
        assertEquals("alex@urbanride.local", request.getEmail());
        assertEquals("9876543210", request.getPhone());
        assertEquals("SecurePass123!", request.getPassword());
        assertEquals(UserRole.PASSENGER, request.getRole());
        System.out.println("TC-1 Passed: UserRegistrationRequest fields validated");
    }

    @Test
    void testcase2_UserLoginRequest() {
        UserLoginRequest request = new UserLoginRequest();
        request.setEmail("admin@urbanride.local");
        request.setPassword("adminpass");

        assertNotNull(request);
        assertEquals("admin@urbanride.local", request.getEmail());
        assertEquals("adminpass", request.getPassword());
        System.out.println("TC-2 Passed: UserLoginRequest attributes verified");
    }

    @Test
    void testcase3_UserUpdateRequest() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setName("Updated Name");
        request.setEmail("updated@urbanride.local");
        request.setPhone("9123456789");

        assertNotNull(request);
        assertEquals("Updated Name", request.getName());
        assertEquals("updated@urbanride.local", request.getEmail());
        assertEquals("9123456789", request.getPhone());
        System.out.println("TC-3 Passed: UserUpdateRequest attributes verified");
    }

    @Test
    void testcase4_UserResponse() {
        UserResponse response = UserResponse.builder()
                .id(10L)
                .name("Driver Dave")
                .email("dave@urbanride.local")
                .phone("9123456789")
                .role(UserRole.DRIVER)
                .build();

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Driver Dave", response.getName());
        assertEquals(UserRole.DRIVER, response.getRole());
        assertEquals("dave@urbanride.local", response.getEmail());
        System.out.println("TC-4 Passed: UserResponse mapping verified");
    }

    @Test
    void testcase5_DriverResponse() {
        DriverResponse response = DriverResponse.builder()
                .userId(5L)
                .available(true)
                .latitude(17.3850)
                .longitude(78.4867)
                .build();

        assertNotNull(response);
        assertEquals(5L, response.getUserId());
        assertTrue(response.getAvailable());
        assertEquals(17.3850, response.getLatitude(), 0.0001);
        assertEquals(78.4867, response.getLongitude(), 0.0001);
        System.out.println("TC-5 Passed: DriverResponse properties verified");
    }

    @Test
    void testcase6_DtoNullSafety() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        assertNull(request.getName());
        assertNull(request.getEmail());
        assertNull(request.getPassword());
        assertNull(request.getRole());

        UserLoginRequest login = new UserLoginRequest();
        assertNull(login.getEmail());
        assertNull(login.getPassword());
        System.out.println("TC-6 Passed: DTO null safety verified");
    }
}
