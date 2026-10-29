package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.entity.Booking;
import com.klef.ms.sdp.entity.BookingStatus;
import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.entity.UserRole;
import com.klef.ms.sdp.entity.VehicleType;

public class UserCrudTest {

    private Map<Long, User> userDb;
    private Map<Long, Booking> bookingDb;
    private long userSequence;
    private long bookingSequence;

    @BeforeEach
    void setUp() {
        userDb = new HashMap<>();
        bookingDb = new HashMap<>();
        userSequence = 1L;
        bookingSequence = 1L;
    }

    @Test
    void testCreateUser() {
        User user = User.builder()
                .id(userSequence++)
                .name("Test User")
                .email("testuser@urbanride.com")
                .phone("9876543210")
                .password("hashed_pwd")
                .role(UserRole.PASSENGER)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        userDb.put(user.getId(), user);

        assertNotNull(user.getId());
        assertEquals(1, userDb.size());
        assertEquals("testuser@urbanride.com", userDb.get(user.getId()).getEmail());
    }

    @Test
    void testReadUser() {
        User user = User.builder()
                .id(userSequence++)
                .name("John Doe")
                .email("john@urbanride.com")
                .phone("9876543211")
                .password("secret")
                .role(UserRole.PASSENGER)
                .createdAt(LocalDateTime.now())
                .build();
        userDb.put(user.getId(), user);

        User found = userDb.get(user.getId());
        assertNotNull(found);
        assertEquals("John Doe", found.getName());
        assertEquals(UserRole.PASSENGER, found.getRole());
    }

    @Test
    void testUpdateUser() {
        User user = User.builder()
                .id(userSequence++)
                .name("Alice")
                .email("alice@urbanride.com")
                .phone("9876543212")
                .password("old_pass")
                .role(UserRole.PASSENGER)
                .createdAt(LocalDateTime.now())
                .build();
        userDb.put(user.getId(), user);

        User existing = userDb.get(user.getId());
        existing.setName("Alice Updated");
        existing.setPhone("9998887776");
        existing.setUpdatedAt(LocalDateTime.now());
        userDb.put(existing.getId(), existing);

        User updated = userDb.get(user.getId());
        assertEquals("Alice Updated", updated.getName());
        assertEquals("9998887776", updated.getPhone());
        assertNotNull(updated.getUpdatedAt());
    }

    @Test
    void testDeleteUser() {
        User user = User.builder()
                .id(userSequence++)
                .name("To Delete")
                .email("delete@urbanride.com")
                .phone("9876543213")
                .role(UserRole.PASSENGER)
                .build();
        userDb.put(user.getId(), user);
        assertEquals(1, userDb.size());

        userDb.remove(user.getId());
        assertEquals(0, userDb.size());
        assertNull(userDb.get(user.getId()));
    }

    @Test
    void testCreateBooking() {
        Booking booking = Booking.builder()
                .id(bookingSequence++)
                .passengerId(1L)
                .pickupAddress("MG Road, Bangalore")
                .destinationAddress("Indiranagar, Bangalore")
                .vehicleType(VehicleType.CAB)
                .status(BookingStatus.BOOKED)
                .createdAt(LocalDateTime.now())
                .build();
        bookingDb.put(booking.getId(), booking);

        assertEquals(1, bookingDb.size());
        assertEquals(BookingStatus.BOOKED, bookingDb.get(booking.getId()).getStatus());
    }

    @Test
    void testReadBooking() {
        Booking booking = Booking.builder()
                .id(bookingSequence++)
                .passengerId(2L)
                .driverId(10L)
                .pickupAddress("Ameerpet, Hyderabad")
                .destinationAddress("Hitec City, Hyderabad")
                .vehicleType(VehicleType.AUTO)
                .status(BookingStatus.BOOKED)
                .createdAt(LocalDateTime.now())
                .build();
        bookingDb.put(booking.getId(), booking);

        Booking retrieved = bookingDb.get(booking.getId());
        assertNotNull(retrieved);
        assertEquals(2L, retrieved.getPassengerId());
        assertEquals(10L, retrieved.getDriverId());
        assertEquals(BookingStatus.BOOKED, retrieved.getStatus());
    }

    @Test
    void testUpdateBookingStatus() {
        Booking booking = Booking.builder()
                .id(bookingSequence++)
                .passengerId(3L)
                .pickupAddress("Airport")
                .destinationAddress("Hotel")
                .vehicleType(VehicleType.CAB_PREMIUM)
                .status(BookingStatus.BOOKED)
                .createdAt(LocalDateTime.now())
                .build();
        bookingDb.put(booking.getId(), booking);

        Booking current = bookingDb.get(booking.getId());
        current.setStatus(BookingStatus.COMPLETED);
        current.setUpdatedAt(LocalDateTime.now());
        bookingDb.put(current.getId(), current);

        Booking updated = bookingDb.get(booking.getId());
        assertEquals(BookingStatus.COMPLETED, updated.getStatus());
        assertNotNull(updated.getUpdatedAt());
    }

    @Test
    void testDeleteBooking() {
        Booking booking = Booking.builder()
                .id(bookingSequence++)
                .passengerId(4L)
                .pickupAddress("Station")
                .destinationAddress("Home")
                .vehicleType(VehicleType.BIKE)
                .status(BookingStatus.CANCELLED)
                .createdAt(LocalDateTime.now())
                .build();
        bookingDb.put(booking.getId(), booking);
        assertEquals(1, bookingDb.size());

        bookingDb.remove(booking.getId());
        assertTrue(bookingDb.isEmpty());
        assertNull(bookingDb.get(booking.getId()));
    }
}
