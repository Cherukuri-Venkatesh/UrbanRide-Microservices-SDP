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

    
    @PostMapping
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        UserResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

   
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> loginUser(@Valid @RequestBody UserLoginRequest request) {
        return ResponseEntity.ok(Map.of("token", userService.loginUser(request)));
    }

    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }



    @PreAuthorize("hasAnyRole('ADMIN', 'PASSENGER', 'DRIVER')")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        validateUserOrAdminAccess(id, userDetails);
        return ResponseEntity.ok(userService.getUserById(id));
    }

    
    @PreAuthorize("hasAnyRole('ADMIN', 'PASSENGER', 'DRIVER')")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        validateUserOrAdminAccess(id, userDetails);
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

  
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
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