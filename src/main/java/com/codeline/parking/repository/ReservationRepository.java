package com.codeline.parking.repository;

import com.codeline.parking.model.Reservation;
import com.codeline.parking.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findAllByOrderByCreatedAtDesc();
    List<Reservation> findByStatusAndExpiresAtAfter(ReservationStatus status, Instant now);
    Optional<Reservation> findFirstBySpotIdAndStatusAndExpiresAtAfter(Long spotId, ReservationStatus status, Instant now);
    Optional<Reservation> findFirstByVehicleIdAndStatusAndExpiresAtAfter(Long vehicleId, ReservationStatus status, Instant now);
}
