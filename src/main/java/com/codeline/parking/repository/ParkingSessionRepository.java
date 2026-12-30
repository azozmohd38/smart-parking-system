package com.codeline.parking.repository;

import com.codeline.parking.model.ParkingSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ParkingSessionRepository extends JpaRepository<ParkingSession, Long> {
    List<ParkingSession> findByExitTimeIsNullOrderByEntryTimeDesc();
    List<ParkingSession> findAllByOrderByEntryTimeDesc();
    List<ParkingSession> findByVehiclePlateNumberContainingIgnoreCaseOrderByEntryTimeDesc(String plate);
    boolean existsBySpotIdAndExitTimeIsNull(Long spotId);
    boolean existsByVehicleIdAndExitTimeIsNull(Long vehicleId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ParkingSession s where s.id = :id")
    Optional<ParkingSession> lockById(@Param("id") Long id);

    @Query("select sum(s.fee) from ParkingSession s where s.exitTime >= :start and s.exitTime < :end")
    BigDecimal revenueBetween(@Param("start") Instant start, @Param("end") Instant end);
}
