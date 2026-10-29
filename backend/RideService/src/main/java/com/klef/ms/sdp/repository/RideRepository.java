package com.klef.ms.sdp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.ms.sdp.entity.Ride;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long>
{
    List<Ride> findByPassengerId(Long passengerId);
    List<Ride> findByDriverId(Long driverId);
    List<Ride> findByPickupAddressContainingIgnoreCase(String pickupAddress);
    List<Ride> findByDestinationAddressContainingIgnoreCase(String destinationAddress);
    List<Ride> findByPickupAddressContainingIgnoreCaseOrDestinationAddressContainingIgnoreCase(String pickupAddress, String destinationAddress);
}

