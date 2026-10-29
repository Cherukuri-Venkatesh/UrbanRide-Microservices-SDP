package com.klef.ms.sdp.controller;

import java.util.List;
import java.util.Map;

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

    @GetMapping("/")
    public String home() {
        return "Booking Service Project";
    }

    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @PostMapping("/add")
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        validatePassengerBookingOwnership(request.getPassengerId(), userDetails);
        BookingResponse response = userService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/displayall")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        return ResponseEntity.ok(userService.getAllBookings());
    }

    @PreAuthorize("hasAnyRole('PASSENGER', 'DRIVER', 'ADMIN')")
    @GetMapping("/display/{id}")
    public ResponseEntity<BookingResponse> getBookingById(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        BookingResponse booking = userService.getBookingById(id);
        validateBookingViewAccess(booking, userDetails);
        return ResponseEntity.ok(booking);
    }

    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @GetMapping("/displaybypassenger/{passengerId}")
    public ResponseEntity<List<BookingResponse>> getBookingsByPassengerId(
            @PathVariable("passengerId") Long passengerId,
            @AuthenticationPrincipal UserDetails userDetails) {
        validatePassengerBookingOwnership(passengerId, userDetails);
        return ResponseEntity.ok(userService.getBookingsByPassengerId(passengerId));
    }

    @PreAuthorize("hasAnyRole('PASSENGER', 'DRIVER', 'ADMIN')")
    @GetMapping("/displaybyaddress")
    public ResponseEntity<List<BookingResponse>> getBookingsByPickupOrDestination(
            @org.springframework.web.bind.annotation.RequestParam(value = "pickup", required = false) String pickup,
            @org.springframework.web.bind.annotation.RequestParam(value = "destination", required = false) String destination,
            @org.springframework.web.bind.annotation.RequestParam(value = "query", required = false) String query) {
        return ResponseEntity.ok(userService.getBookingsByPickupOrDestination(pickup, destination, query));
    }

    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @PutMapping("/update/{id}")
    public ResponseEntity<BookingResponse> updateBooking(
            @PathVariable("id") Long id,
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        BookingResponse booking = userService.getBookingById(id);
        validatePassengerBookingOwnership(booking.getPassengerId(), userDetails);
        return ResponseEntity.ok(userService.updateBooking(id, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @org.springframework.web.bind.annotation.DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, String>> deleteBooking(@PathVariable("id") Long id) {
        userService.deleteBooking(id);
        return ResponseEntity.ok(Map.of("message", "Booking deleted successfully."));
    }

    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @PutMapping("/updatestatus/{id}")
    public ResponseEntity<BookingResponse> updateBookingStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody BookingStatusUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        BookingResponse booking = userService.getBookingById(id);
        validateDriverBookingAccess(booking, userDetails);
        return ResponseEntity.ok(userService.updateBookingStatus(id, request));
    }

    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @PutMapping("/cancel/{id}")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        BookingResponse booking = userService.getBookingById(id);
        validatePassengerCancelAccess(booking, userDetails);
        return ResponseEntity.ok(userService.cancelBooking(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DRIVER')")
    @PutMapping("/updateridedetails/{id}")
    public ResponseEntity<BookingResponse> updateBookingRideDetails(
            @PathVariable("id") Long id,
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
