package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.BookingRequest;
import com.klef.ms.sdp.dto.BookingResponse;
import com.klef.ms.sdp.dto.BookingStatusUpdateRequest;
import com.klef.ms.sdp.dto.UserLoginRequest;
import com.klef.ms.sdp.dto.UserRegistrationRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.dto.UserUpdateRequest;
import java.util.List;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {
    UserResponse registerUser(UserRegistrationRequest request);
    String loginUser(UserLoginRequest request);
    UserResponse getUserById(Long id);
    List<UserResponse> getAllUsers();
    UserResponse updateUser(Long id, UserUpdateRequest request);
    void deleteUser(Long id);

    BookingResponse createBooking(BookingRequest request);
    BookingResponse getBookingById(Long id);
    List<BookingResponse> getBookingsByPassengerId(Long passengerId);
    List<BookingResponse> getAllBookings();
    BookingResponse updateBookingStatus(Long bookingId, BookingStatusUpdateRequest request);
    BookingResponse cancelBooking(Long bookingId);
    BookingResponse updateBookingRideDetails(Long bookingId, Long driverId, Long rideId);
}
