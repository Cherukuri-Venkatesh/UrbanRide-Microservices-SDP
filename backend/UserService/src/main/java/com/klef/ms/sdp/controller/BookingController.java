package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.BookingRequest;
import com.klef.ms.sdp.dto.BookingResponse;
import com.klef.ms.sdp.dto.BookingStatusUpdateRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.service.UserService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/bookings")
@CrossOrigin("*")
public class BookingController {

    private final UserService userService;

    public BookingController(UserService userService) {
        this.userService = userService;
    }

    
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        validatePassengerBookingOwnership(request.getPassengerId(), userDetails);
        BookingResponse response = userService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }



    @PreAuthorize("hasAnyRole('PASSENGER', 'DRIVER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBookingById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        BookingResponse booking = userService.getBookingById(id);
        validateBookingViewAccess(booking, userDetails);
        return ResponseEntity.ok(booking);
    }

    
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @GetMapping("/passenger/{passengerId}")
    public ResponseEntity<List<BookingResponse>> getBookingsByPassengerId(
            @PathVariable Long passengerId,
            @AuthenticationPrincipal UserDetails userDetails) {
        validatePassengerBookingOwnership(passengerId, userDetails);
        return ResponseEntity.ok(userService.getBookingsByPassengerId(passengerId));
    }

    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        return ResponseEntity.ok(userService.getAllBookings());
    }


    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @PutMapping("/{id}/status")
    public ResponseEntity<BookingResponse> updateBookingStatus(
            @PathVariable Long id,
            @Valid @RequestBody BookingStatusUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        BookingResponse booking = userService.getBookingById(id);
        validateDriverBookingAccess(booking, userDetails);
        return ResponseEntity.ok(userService.updateBookingStatus(id, request));
    }

    // PASSENGER or ADMIN: Passenger can only cancel their own booking
    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @PutMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        BookingResponse booking = userService.getBookingById(id);
        validatePassengerCancelAccess(booking, userDetails);
        return ResponseEntity.ok(userService.cancelBooking(id));
    }

    
    @PreAuthorize("hasAnyRole('ADMIN', 'DRIVER')")
    @PutMapping("/{id}/ride-details")
    public ResponseEntity<BookingResponse> updateBookingRideDetails(
            @PathVariable Long id,
            @RequestBody BookingRideDetailsRequest request) {
        return ResponseEntity.ok(userService.updateBookingRideDetails(id, request.getDriverId(), request.getRideId()));
    }

    private void validatePassengerBookingOwnership(Long passengerId, UserDetails userDetails) {
        if (userDetails == null) {
            throw new AccessDeniedException("Authentication is required");
        }
        if (isAdmin(userDetails)) {
            return;
        }
        UserResponse passenger = userService.getUserById(passengerId);
        if (!passenger.getEmail().equalsIgnoreCase(userDetails.getUsername())) {
            throw new AccessDeniedException("Access denied: Passengers can only manage their own bookings");
        }
    }

    private void validateBookingViewAccess(BookingResponse booking, UserDetails userDetails) {
        if (userDetails == null) {
            throw new AccessDeniedException("Authentication is required");
        }
        if (isAdmin(userDetails)) {
            return;
        }
     
        UserResponse passenger = userService.getUserById(booking.getPassengerId());
        if (passenger.getEmail().equalsIgnoreCase(userDetails.getUsername())) {
            return;
        }
        
        if (booking.getDriverId() != null) {
            UserResponse driver = userService.getUserById(booking.getDriverId());
            if (driver.getEmail().equalsIgnoreCase(userDetails.getUsername())) {
                return;
            }
        }
        throw new AccessDeniedException("Access denied: You do not have permission to view this booking");
    }

    private void validateDriverBookingAccess(BookingResponse booking, UserDetails userDetails) {
        if (userDetails == null) {
            throw new AccessDeniedException("Authentication is required");
        }
        if (isAdmin(userDetails)) {
            return;
        }
        if (booking.getDriverId() == null) {
            throw new AccessDeniedException("Access denied: No driver is assigned to this booking yet");
        }
        UserResponse driver = userService.getUserById(booking.getDriverId());
        if (!driver.getEmail().equalsIgnoreCase(userDetails.getUsername())) {
            throw new AccessDeniedException("Access denied: Drivers can only update their assigned bookings");
        }
    }

    private void validatePassengerCancelAccess(BookingResponse booking, UserDetails userDetails) {
        if (userDetails == null) {
            throw new AccessDeniedException("Authentication is required");
        }
        if (isAdmin(userDetails)) {
            return;
        }
        UserResponse passenger = userService.getUserById(booking.getPassengerId());
        if (!passenger.getEmail().equalsIgnoreCase(userDetails.getUsername())) {
            throw new AccessDeniedException("Access denied: Passengers can only cancel their own bookings");
        }
    }

    private boolean isAdmin(UserDetails userDetails) {
        return userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    public static class BookingRideDetailsRequest {
        private Long driverId;
        private Long rideId;

        public Long getDriverId() {
            return driverId;
        }

        public void setDriverId(Long driverId) {
            this.driverId = driverId;
        }

        public Long getRideId() {
            return rideId;
        }

        public void setRideId(Long rideId) {
            this.rideId = rideId;
        }
    }
}