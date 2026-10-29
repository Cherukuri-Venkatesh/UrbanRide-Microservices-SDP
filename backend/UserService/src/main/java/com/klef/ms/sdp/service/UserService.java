package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.BookingRequest;
import com.klef.ms.sdp.dto.BookingResponse;
import com.klef.ms.sdp.dto.BookingStatusUpdateRequest;
import com.klef.ms.sdp.dto.UserLoginRequest;
import com.klef.ms.sdp.dto.UserRegistrationRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.dto.UserUpdateRequest;
import com.klef.ms.sdp.entity.UserRole;
import java.util.List;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {
    UserResponse registerUser(UserRegistrationRequest request);
    String loginUser(UserLoginRequest request);
    UserResponse getUserById(Long id);
    List<UserResponse> getAllUsers();
    List<UserResponse> getUsersByRole(UserRole role);
    List<UserResponse> getAllPassengers();
    List<UserResponse> getAllDrivers();
    UserResponse updateUser(Long id, UserUpdateRequest request);
    void deleteUser(Long id);

    BookingResponse createBooking(BookingRequest request);
    BookingResponse getBookingById(Long id);
    List<BookingResponse> getBookingsByPassengerId(Long passengerId);
    List<BookingResponse> getAllBookings();
    List<BookingResponse> getBookingsByPickupOrDestination(String pickup, String destination, String query);
    BookingResponse updateBooking(Long bookingId, BookingRequest request);
    BookingResponse updateBookingStatus(Long bookingId, BookingStatusUpdateRequest request);
    BookingResponse cancelBooking(Long bookingId);
    void deleteBooking(Long bookingId);
    BookingResponse updateBookingRideDetails(Long bookingId, Long driverId, Long rideId);

    com.klef.ms.sdp.dto.DriverResponse getDriverProfile(Long userId);
    List<com.klef.ms.sdp.dto.DriverResponse> getAllDriverProfiles();
    List<com.klef.ms.sdp.dto.RideResponse> getRidesByPassengerId(Long passengerId);
    List<com.klef.ms.sdp.dto.RideResponse> getRidesByDriverId(Long driverId);
}

