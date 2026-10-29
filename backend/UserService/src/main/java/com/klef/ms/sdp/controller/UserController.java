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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.UserLoginRequest;
import com.klef.ms.sdp.dto.UserRegistrationRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.dto.UserUpdateRequest;
import com.klef.ms.sdp.service.UserService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/users")
@CrossOrigin("*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String home() {
        return "User Service Project";
    }

    @PostMapping("/add")
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        UserResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> loginUser(@Valid @RequestBody UserLoginRequest request) {
        return ResponseEntity.ok(Map.of("token", userService.loginUser(request)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/displayall")
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @org.springframework.web.bind.annotation.RequestParam(value = "role", required = false) String role) {
        if (role != null && !role.trim().isEmpty()) {
            try {
                com.klef.ms.sdp.entity.UserRole userRole = com.klef.ms.sdp.entity.UserRole.valueOf(role.trim().toUpperCase());
                return ResponseEntity.ok(userService.getUsersByRole(userRole));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.ok(List.of());
            }
        }
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/displaypassengers")
    public ResponseEntity<List<UserResponse>> getAllPassengers() {
        return ResponseEntity.ok(userService.getAllPassengers());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PASSENGER')")
    @GetMapping("/displaydrivers")
    public ResponseEntity<List<UserResponse>> getAllDrivers() {
        return ResponseEntity.ok(userService.getAllDrivers());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/displaybyrole/{role}")
    public ResponseEntity<List<UserResponse>> getUsersByRole(@PathVariable("role") String role) {
        try {
            com.klef.ms.sdp.entity.UserRole userRole = com.klef.ms.sdp.entity.UserRole.valueOf(role.trim().toUpperCase());
            return ResponseEntity.ok(userService.getUsersByRole(userRole));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(List.of());
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PASSENGER', 'DRIVER')")
    @GetMapping("/display/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        validateUserOrAdminAccess(id, userDetails);
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PASSENGER', 'DRIVER')")
    @PutMapping("/update/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable("id") Long id,
            @Valid @RequestBody UserUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        validateUserOrAdminAccess(id, userDetails);
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable("id") Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "User deleted successfully."));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DRIVER', 'PASSENGER')")
    @GetMapping("/driverprofile/{userId}")
    public ResponseEntity<com.klef.ms.sdp.dto.DriverResponse> getDriverProfile(@PathVariable("userId") Long userId) {
        return ResponseEntity.ok(userService.getDriverProfile(userId));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PASSENGER')")
    @GetMapping("/displaydriverprofiles")
    public ResponseEntity<List<com.klef.ms.sdp.dto.DriverResponse>> getAllDriverProfiles() {
        return ResponseEntity.ok(userService.getAllDriverProfiles());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PASSENGER')")
    @GetMapping("/displayridesbypassenger/{passengerId}")
    public ResponseEntity<List<com.klef.ms.sdp.dto.RideResponse>> getRidesByPassengerId(@PathVariable("passengerId") Long passengerId) {
        return ResponseEntity.ok(userService.getRidesByPassengerId(passengerId));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DRIVER')")
    @GetMapping("/displayridesbydriver/{driverId}")
    public ResponseEntity<List<com.klef.ms.sdp.dto.RideResponse>> getRidesByDriverId(@PathVariable("driverId") Long driverId) {
        return ResponseEntity.ok(userService.getRidesByDriverId(driverId));
    }

    private void validateUserOrAdminAccess(Long targetId, UserDetails userDetails) {
        if (userDetails == null) {
            throw new AccessDeniedException("Authentication is required to access this resource");
        }
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin) {
            return;
        }

        UserResponse targetUser = userService.getUserById(targetId);
        if (!targetUser.getEmail().equalsIgnoreCase(userDetails.getUsername())) {
            throw new AccessDeniedException("Access denied: You can only view or modify your own profile");
        }
    }
}
