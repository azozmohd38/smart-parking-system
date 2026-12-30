package com.codeline.parking.repository;

import com.codeline.parking.model.Vehicle;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findAllByOrderByPlateNumberAsc();
    List<Vehicle> findByPlateNumberContainingIgnoreCaseOrOwnerNameContainingIgnoreCaseOrderByPlateNumberAsc(String plate, String owner);
    boolean existsByPlateNumberIgnoreCase(String plateNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Vehicle v where v.id = :id")
    Optional<Vehicle> lockById(@Param("id") Long id);
}
