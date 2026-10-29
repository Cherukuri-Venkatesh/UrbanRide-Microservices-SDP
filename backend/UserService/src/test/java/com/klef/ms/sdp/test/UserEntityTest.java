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

import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.entity.UserRole;

public class UserEntityTest {

    private User user;

    @BeforeAll
    static void initAll() {
        System.out.println("***** UserEntity JUnit Tests Started *****");
    }

    @BeforeEach
    void setUp() {
        System.out.println("*** Setting Up User Entity ***");
        user = User.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@urbanride.local")
                .phone("9876543210")
                .password("encoded_pass_123")
                .role(UserRole.PASSENGER)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testcase1_UserNotNull() {
        assertNotNull(user);
        System.out.println("TC-1 Passed: User instance is not null");
    }

    @Test
    void testcase2_UserAttributes() {
        assertEquals(1L, user.getId());
        assertEquals("John Doe", user.getName());
        assertEquals("john.doe@urbanride.local", user.getEmail());
        assertEquals("9876543210", user.getPhone());
        assertEquals("encoded_pass_123", user.getPassword());
        assertEquals(UserRole.PASSENGER, user.getRole());
        assertNotNull(user.getCreatedAt());
        System.out.println("TC-2 Passed: User attributes match expected values");
    }

    @Test
    void testcase3_UserRoleTransitions() {
        user.setRole(UserRole.DRIVER);
        assertEquals(UserRole.DRIVER, user.getRole());

        user.setRole(UserRole.ADMIN);
        assertEquals(UserRole.ADMIN, user.getRole());
        System.out.println("TC-3 Passed: User role transitions work correctly");
    }

    @Test
    void testcase4_UpdateUserFields() {
        user.setName("Jane Smith");
        user.setEmail("jane.smith@urbanride.local");
        user.setPhone("9123456780");

        assertEquals("Jane Smith", user.getName());
        assertEquals("jane.smith@urbanride.local", user.getEmail());
        assertEquals("9123456780", user.getPhone());
        System.out.println("TC-4 Passed: Updating user fields functions correctly");
    }

    @Test
    void testcase5_UserEquality() {
        User sameUser = User.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@urbanride.local")
                .phone("9876543210")
                .password("encoded_pass_123")
                .role(UserRole.PASSENGER)
                .createdAt(user.getCreatedAt())
                .build();

        assertEquals(user, sameUser);

        User differentUser = User.builder()
                .id(2L)
                .name("Alice")
                .email("alice@urbanride.local")
                .phone("9998887776")
                .password("pass")
                .role(UserRole.ADMIN)
                .build();

        assertNotEquals(user, differentUser);
        System.out.println("TC-5 Passed: User equality and inequality verified");
    }

    @Test
    void testcase6_UninitializedFields() {
        User emptyUser = new User();
        assertNull(emptyUser.getId());
        assertNull(emptyUser.getName());
        assertNull(emptyUser.getEmail());
        assertNull(emptyUser.getRole());
        System.out.println("TC-6 Passed: Uninitialized entity fields are null");
    }
}
