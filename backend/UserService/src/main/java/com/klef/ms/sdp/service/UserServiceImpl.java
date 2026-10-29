package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.BookingRequest;
import com.klef.ms.sdp.dto.BookingResponse;
import com.klef.ms.sdp.dto.BookingStatusUpdateRequest;
import com.klef.ms.sdp.dto.UserLoginRequest;
import com.klef.ms.sdp.dto.UserRegistrationRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.dto.UserUpdateRequest;
import com.klef.ms.sdp.entity.Booking;
import com.klef.ms.sdp.entity.BookingStatus;
import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.entity.UserRole;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.BookingRepository;
import com.klef.ms.sdp.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import com.klef.ms.sdp.security.JwtUtil;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final com.klef.ms.sdp.client.DriverClient driverClient;
    private final com.klef.ms.sdp.client.RideClient rideClient;

    public UserServiceImpl(UserRepository userRepository, BookingRepository bookingRepository,
            PasswordEncoder passwordEncoder, JwtUtil jwtUtil,
            com.klef.ms.sdp.client.DriverClient driverClient,
            com.klef.ms.sdp.client.RideClient rideClient) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.driverClient = driverClient;
        this.rideClient = rideClient;
    }

    @Override
    public UserResponse registerUser(UserRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);
        return mapToUserResponse(savedUser);
    }

    @Override
    public String loginUser(UserLoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password"));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToUserResponse(user);
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserResponse> getUsersByRole(UserRole role) {
        return userRepository.findByRoleOrderByNameAsc(role).stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserResponse> getAllPassengers() {
        return getUsersByRole(UserRole.PASSENGER);
    }

    @Override
    public List<UserResponse> getAllDrivers() {
        return getUsersByRole(UserRole.DRIVER);
    }

    @Override
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!Objects.equals(user.getEmail(), request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        userRepository.delete(user);
    }

    @Override
    public BookingResponse createBooking(BookingRequest request) {
        User passenger = userRepository.findById(request.getPassengerId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (passenger.getRole() != UserRole.PASSENGER) {
            throw new IllegalArgumentException("User is not a passenger");
        }

        Booking booking = Booking.builder()
                .passengerId(passenger.getId())
                .driverId(null)
                .rideId(null)
                .pickupAddress(request.getPickupAddress())
                .destinationAddress(request.getDestinationAddress())
                .vehicleType(request.getVehicleType())
                .status(BookingStatus.BOOKED)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Booking savedBooking = bookingRepository.save(booking);
        return mapToBookingResponse(savedBooking);
    }

    @Override
    public BookingResponse getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        return mapToBookingResponse(booking);
    }

    @Override
    public List<BookingResponse> getBookingsByPassengerId(Long passengerId) {
        return bookingRepository.findByPassengerIdOrderByCreatedAtDesc(passengerId).stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponse> getBookingsByPickupOrDestination(String pickup, String destination, String query) {
        List<Booking> list;
        if (query != null && !query.trim().isEmpty()) {
            list = bookingRepository.findByPickupAddressContainingIgnoreCaseOrDestinationAddressContainingIgnoreCase(query.trim(), query.trim());
        } else if (pickup != null && !pickup.trim().isEmpty() && destination != null && !destination.trim().isEmpty()) {
            list = bookingRepository.findByPickupAddressContainingIgnoreCaseOrDestinationAddressContainingIgnoreCase(pickup.trim(), destination.trim());
        } else if (pickup != null && !pickup.trim().isEmpty()) {
            list = bookingRepository.findByPickupAddressContainingIgnoreCase(pickup.trim());
        } else if (destination != null && !destination.trim().isEmpty()) {
            list = bookingRepository.findByDestinationAddressContainingIgnoreCase(destination.trim());
        } else {
            list = bookingRepository.findAll();
        }
        return list.stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BookingResponse updateBooking(Long bookingId, BookingRequest request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (request.getPickupAddress() != null && !request.getPickupAddress().trim().isEmpty()) {
            booking.setPickupAddress(request.getPickupAddress());
        }
        if (request.getDestinationAddress() != null && !request.getDestinationAddress().trim().isEmpty()) {
            booking.setDestinationAddress(request.getDestinationAddress());
        }
        if (request.getVehicleType() != null) {
            booking.setVehicleType(request.getVehicleType());
        }
        booking.setUpdatedAt(LocalDateTime.now());
        Booking saved = bookingRepository.save(booking);
        return mapToBookingResponse(saved);
    }

    @Override
    public void deleteBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        bookingRepository.delete(booking);
    }

    @Override
    public BookingResponse updateBookingStatus(Long bookingId, BookingStatusUpdateRequest request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        BookingStatus currentStatus = booking.getStatus();
        BookingStatus newStatus = request.getStatus();

        boolean validTransition = isValidBookingStatusTransition(currentStatus, newStatus);
        if (!validTransition) {
            throw new IllegalArgumentException("Invalid booking status transition");
        }

        booking.setStatus(newStatus);
        booking.setUpdatedAt(LocalDateTime.now());
        Booking updatedBooking = bookingRepository.save(booking);
        return mapToBookingResponse(updatedBooking);
    }

    @Override
    public BookingResponse cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getStatus() != BookingStatus.BOOKED) {
            throw new IllegalArgumentException("Only booked bookings can be cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setUpdatedAt(LocalDateTime.now());
        Booking updatedBooking = bookingRepository.save(booking);
        return mapToBookingResponse(updatedBooking);
    }

    @Override
    public BookingResponse updateBookingRideDetails(Long bookingId, Long driverId, Long rideId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        booking.setDriverId(driverId);
        booking.setRideId(rideId);
        booking.setUpdatedAt(LocalDateTime.now());

        Booking updatedBooking = bookingRepository.save(booking);
        return mapToBookingResponse(updatedBooking);
    }

    private boolean isValidBookingStatusTransition(BookingStatus currentStatus, BookingStatus newStatus) {
        if (currentStatus == BookingStatus.BOOKED && (newStatus == BookingStatus.CANCELLED || newStatus == BookingStatus.COMPLETED)) {
            return true;
        }
        return false;
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private BookingResponse mapToBookingResponse(Booking booking) {
        return BookingResponse.builder()
                .id(booking.getId())
                .passengerId(booking.getPassengerId())
                .driverId(booking.getDriverId())
                .rideId(booking.getRideId())
                .pickupAddress(booking.getPickupAddress())
                .destinationAddress(booking.getDestinationAddress())
                .vehicleType(booking.getVehicleType())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }

    @Override
    @io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker(name = "DriverService", fallbackMethod = "driverProfileFallback")
    public com.klef.ms.sdp.dto.DriverResponse getDriverProfile(Long userId) {
        return driverClient.getDriverById(userId);
    }

    public com.klef.ms.sdp.dto.DriverResponse driverProfileFallback(Long userId, Throwable throwable) {
        System.out.println("================================");
        System.out.println("Driver Service is unavailable!");
        System.out.println("Circuit Breaker Fallback executed.");
        System.out.println("================================");
        return com.klef.ms.sdp.dto.DriverResponse.builder()
                .userId(userId)
                .available(false)
                .latitude(0.0)
                .longitude(0.0)
                .build();
    }

    @Override
    @io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker(name = "DriverService", fallbackMethod = "allDriverProfilesFallback")
    public List<com.klef.ms.sdp.dto.DriverResponse> getAllDriverProfiles() {
        return driverClient.getAllDrivers();
    }

    public List<com.klef.ms.sdp.dto.DriverResponse> allDriverProfilesFallback(Throwable throwable) {
        System.out.println("================================");
        System.out.println("Driver Service is unavailable!");
        System.out.println("Circuit Breaker Fallback executed.");
        System.out.println("================================");
        return java.util.Collections.emptyList();
    }

    @Override
    @io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker(name = "RideService", fallbackMethod = "ridesByPassengerFallback")
    public List<com.klef.ms.sdp.dto.RideResponse> getRidesByPassengerId(Long passengerId) {
        return rideClient.getRidesByPassengerId(passengerId);
    }

    public List<com.klef.ms.sdp.dto.RideResponse> ridesByPassengerFallback(Long passengerId, Throwable throwable) {
        System.out.println("================================");
        System.out.println("Ride Service is unavailable!");
        System.out.println("Circuit Breaker Fallback executed.");
        System.out.println("================================");
        return java.util.Collections.emptyList();
    }

    @Override
    @io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker(name = "RideService", fallbackMethod = "ridesByDriverFallback")
    public List<com.klef.ms.sdp.dto.RideResponse> getRidesByDriverId(Long driverId) {
        return rideClient.getRidesByDriverId(driverId);
    }

    public List<com.klef.ms.sdp.dto.RideResponse> ridesByDriverFallback(Long driverId, Throwable throwable) {
        System.out.println("================================");
        System.out.println("Ride Service is unavailable!");
        System.out.println("Circuit Breaker Fallback executed.");
        System.out.println("================================");
        return java.util.Collections.emptyList();
    }
}
