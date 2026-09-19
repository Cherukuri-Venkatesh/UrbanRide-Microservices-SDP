package com.klef.ms.sdp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.ms.sdp.entity.Vehicle;
import com.klef.ms.sdp.entity.VehicleStatus;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByUserId(Long userId);

    long countByUserId(Long userId);

    Optional<Vehicle> findByUserIdAndStatus(Long userId, VehicleStatus status);

    Optional<Vehicle> findByIdAndUserId(Long id, Long userId);
}
