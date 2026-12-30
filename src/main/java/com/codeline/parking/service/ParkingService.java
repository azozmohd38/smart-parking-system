package com.codeline.parking.service;

import com.codeline.parking.dto.SpotView;
import com.codeline.parking.model.*;
import com.codeline.parking.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@Transactional
public class ParkingService {
    private final ParkingSpotRepository spots;
    private final VehicleRepository vehicles;
    private final ReservationRepository reservations;
    private final ParkingSessionRepository sessions;

    public ParkingService(ParkingSpotRepository spots, VehicleRepository vehicles,
                          ReservationRepository reservations, ParkingSessionRepository sessions) {
        this.spots = spots;
        this.vehicles = vehicles;
        this.reservations = reservations;
        this.sessions = sessions;
    }

    public void addSpot(String code, String zone, BigDecimal rate) {
        code = clean(code, "Spot code", 16).toUpperCase(Locale.ROOT);
        zone = clean(zone, "Zone", 40);
        if (rate == null || rate.compareTo(new BigDecimal("0.001")) < 0 ||
                rate.compareTo(new BigDecimal("1000")) > 0 || rate.stripTrailingZeros().scale() > 3) {
            throw new IllegalArgumentException("Rate must be between 0.001 and 1000 OMR, with up to three decimals.");
        }
        if (spots.existsByCodeIgnoreCase(code)) throw new IllegalArgumentException("Spot code already exists.");
        spots.save(new ParkingSpot(code, zone, rate));
    }

    public void registerVehicle(String plate, String owner, String model) {
        plate = clean(plate, "Plate number", 20).toUpperCase(Locale.ROOT);
        owner = clean(owner, "Owner name", 100);
        model = clean(model, "Vehicle model", 80);
        if (vehicles.existsByPlateNumberIgnoreCase(plate)) throw new IllegalArgumentException("Vehicle is already registered.");
        vehicles.save(new Vehicle(plate, owner, model));
    }

    public Reservation reserve(Long vehicleId, Long spotId, int minutes) {
        if (minutes < 15 || minutes > 120) throw new IllegalArgumentException("Choose 15 to 120 minutes.");
        Vehicle vehicle = lockVehicle(vehicleId);
        ParkingSpot spot = lockSpot(spotId);
        Instant now = Instant.now();
        checkVehicleNotParked(vehicleId);
        if (sessions.existsBySpotIdAndExitTimeIsNull(spotId)) throw new IllegalArgumentException("Spot is occupied.");
        if (activeReservationForSpot(spotId, now).isPresent()) throw new IllegalArgumentException("Spot is already reserved.");
        if (activeReservationForVehicle(vehicleId, now).isPresent()) throw new IllegalArgumentException("Vehicle already has a reservation.");
        return reservations.save(new Reservation(vehicle, spot, now, now.plus(minutes, ChronoUnit.MINUTES)));
    }

    public ParkingSession checkIn(Long vehicleId, Long spotId) {
        Vehicle vehicle = lockVehicle(vehicleId);
        ParkingSpot spot = lockSpot(spotId);
        Instant now = Instant.now();
        checkVehicleNotParked(vehicleId);
        if (sessions.existsBySpotIdAndExitTimeIsNull(spotId)) throw new IllegalArgumentException("Spot is occupied.");
        Optional<Reservation> spotReservation = activeReservationForSpot(spotId, now);
        if (spotReservation.isPresent() && !spotReservation.get().getVehicle().getId().equals(vehicleId)) {
            throw new IllegalArgumentException("Spot is reserved for another vehicle.");
        }
        Optional<Reservation> vehicleReservation = activeReservationForVehicle(vehicleId, now);
        if (vehicleReservation.isPresent() && !vehicleReservation.get().getSpot().getId().equals(spotId)) {
            throw new IllegalArgumentException("Vehicle has a reservation for another spot.");
        }
        spotReservation.ifPresent(r -> r.setStatus(ReservationStatus.CHECKED_IN));
        return sessions.save(new ParkingSession(vehicle, spot, now));
    }

    public void cancelReservation(Long reservationId) {
        Reservation initial = reservations.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));
        lockVehicle(initial.getVehicle().getId());
        lockSpot(initial.getSpot().getId());
        // Clear the first read before checking the state under the locks.
        cancelLocked(initial.getId());
    }

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entityManager;

    private void cancelLocked(Long id) {
        Reservation reservation = reservations.findById(id).orElseThrow();
        entityManager.refresh(reservation);
        if (!reservation.isActive(Instant.now())) throw new IllegalArgumentException("Reservation is no longer active.");
        reservation.setStatus(ReservationStatus.CANCELLED);
    }

    public BigDecimal checkOut(Long sessionId) {
        ParkingSession initial = sessions.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Parking session not found."));
        lockVehicle(initial.getVehicle().getId());
        lockSpot(initial.getSpot().getId());
        ParkingSession session = sessions.lockById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Parking session not found."));
        entityManager.refresh(session);
        if (!session.isActive()) throw new IllegalArgumentException("Vehicle has already checked out.");
        Instant now = Instant.now();
        BigDecimal fee = ParkingFeeCalculator.calculate(session.getEntryTime(), now, session.getHourlyRate());
        session.close(now, fee);
        return fee;
    }

    @Transactional(readOnly = true)
    public List<SpotView> getSpotViews() {
        Map<Long, String> occupied = new HashMap<>();
        Map<Long, String> reserved = new HashMap<>();
        for (ParkingSession session : sessions.findByExitTimeIsNullOrderByEntryTimeDesc()) {
            occupied.put(session.getSpot().getId(), session.getVehicle().getPlateNumber());
        }
        for (Reservation reservation : reservations.findByStatusAndExpiresAtAfter(ReservationStatus.RESERVED, Instant.now())) {
            reserved.put(reservation.getSpot().getId(), reservation.getVehicle().getPlateNumber());
        }
        List<SpotView> result = new ArrayList<>();
        for (ParkingSpot spot : spots.findAllByOrderByCodeAsc()) {
            Long id = spot.getId();
            if (occupied.containsKey(id)) result.add(new SpotView(spot, "OCCUPIED", occupied.get(id)));
            else if (reserved.containsKey(id)) result.add(new SpotView(spot, "RESERVED", reserved.get(id)));
            else result.add(new SpotView(spot, "AVAILABLE", ""));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<Vehicle> findVehicles(String search) {
        if (search == null || search.isBlank()) return vehicles.findAllByOrderByPlateNumberAsc();
        return vehicles.findByPlateNumberContainingIgnoreCaseOrOwnerNameContainingIgnoreCaseOrderByPlateNumberAsc(search.trim(), search.trim());
    }

    @Transactional(readOnly = true)
    public List<Reservation> getReservations() { return reservations.findAllByOrderByCreatedAtDesc(); }

    @Transactional(readOnly = true)
    public List<ParkingSession> getActiveSessions() { return sessions.findByExitTimeIsNullOrderByEntryTimeDesc(); }

    @Transactional(readOnly = true)
    public List<ParkingSession> getHistory(String plate) {
        if (plate == null || plate.isBlank()) return sessions.findAllByOrderByEntryTimeDesc();
        return sessions.findByVehiclePlateNumberContainingIgnoreCaseOrderByEntryTimeDesc(plate.trim());
    }

    @Transactional(readOnly = true)
    public BigDecimal getTodayRevenue() {
        ZoneId oman = ZoneId.of("Asia/Muscat");
        LocalDate today = LocalDate.now(oman);
        BigDecimal total = sessions.revenueBetween(today.atStartOfDay(oman).toInstant(), today.plusDays(1).atStartOfDay(oman).toInstant());
        return (total == null ? BigDecimal.ZERO : total).setScale(3);
    }

    private Vehicle lockVehicle(Long id) {
        return vehicles.lockById(id).orElseThrow(() -> new IllegalArgumentException("Vehicle not found."));
    }
    private ParkingSpot lockSpot(Long id) {
        return spots.lockById(id).orElseThrow(() -> new IllegalArgumentException("Spot not found."));
    }
    private void checkVehicleNotParked(Long id) {
        if (sessions.existsByVehicleIdAndExitTimeIsNull(id)) throw new IllegalArgumentException("Vehicle is already parked.");
    }
    private Optional<Reservation> activeReservationForSpot(Long id, Instant now) {
        return reservations.findFirstBySpotIdAndStatusAndExpiresAtAfter(id, ReservationStatus.RESERVED, now);
    }
    private Optional<Reservation> activeReservationForVehicle(Long id, Instant now) {
        return reservations.findFirstByVehicleIdAndStatusAndExpiresAtAfter(id, ReservationStatus.RESERVED, now);
    }
    private String clean(String value, String label, int maxLength) {
        if (value == null || value.isBlank() || value.trim().length() > maxLength) {
            throw new IllegalArgumentException(label + " is required (maximum " + maxLength + " characters).");
        }
        return value.trim();
    }
}
