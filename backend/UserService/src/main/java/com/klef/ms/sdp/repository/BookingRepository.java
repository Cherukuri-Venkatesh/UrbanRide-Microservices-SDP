package com.klef.ms.sdp.repository;

import com.klef.ms.sdp.entity.Booking;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByPassengerId(Long passengerId);
    List<Booking> findByPassengerIdOrderByCreatedAtDesc(Long passengerId);
    List<Booking> findByPickupAddressContainingIgnoreCase(String pickupAddress);
    List<Booking> findByDestinationAddressContainingIgnoreCase(String destinationAddress);
    List<Booking> findByPickupAddressContainingIgnoreCaseOrDestinationAddressContainingIgnoreCase(String pickupAddress, String destinationAddress);
}

