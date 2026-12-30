package com.codeline.parking.service;

import com.codeline.parking.dto.SpotView;
import com.codeline.parking.model.*;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;

@Service
@Transactional
public class ParkingService {
    private final EntityManager em;

    public ParkingService(EntityManager em) { this.em = em; }

    private <T> T require(Class<T> type, Long id) {
        T entity = id == null ? null : em.find(type, id);
        if (entity == null) throw new IllegalArgumentException("Record not found.");
        return entity;
    }

    private String required(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("All fields are required.");
        return value.trim();
    }

    public Vehicle registerVehicle(String plate, String owner, String model) {
        String normalized = required(plate).toUpperCase(Locale.ROOT);
        if (!findVehicles(normalized).stream().filter(v -> v.getPlateNumber().equalsIgnoreCase(normalized)).toList().isEmpty())
            throw new IllegalArgumentException("Vehicle already registered.");
        Vehicle vehicle = new Vehicle(normalized, required(owner), required(model));
        em.persist(vehicle);
        return vehicle;
    }

    public List<Vehicle> findVehicles(String query) {
        String q = "%" + (query == null ? "" : query.trim().toLowerCase(Locale.ROOT)) + "%";
        return em.createQuery("select v from Vehicle v where lower(v.plateNumber) like :q or lower(v.ownerName) like :q order by v.id", Vehicle.class)
            .setParameter("q", q).getResultList();
    }

    public ParkingSpot addSpot(String code, String zone, BigDecimal rate) {
        String normalized = required(code).toUpperCase(Locale.ROOT);
        if (rate == null || rate.signum() <= 0) throw new IllegalArgumentException("Rate must be positive.");
        if (!em.createQuery("select s from ParkingSpot s where upper(s.code) = :code", ParkingSpot.class)
            .setParameter("code", normalized).getResultList().isEmpty())
            throw new IllegalArgumentException("Spot code already exists.");
        ParkingSpot spot = new ParkingSpot(normalized, required(zone), rate);
        em.persist(spot);
        return spot;
    }

    public List<ParkingSession> getActiveSessions() {
        return em.createQuery("select s from ParkingSession s where s.exitTime is null order by s.entryTime desc", ParkingSession.class).getResultList();
    }

    public List<Reservation> getReservations() {
        return em.createQuery("select r from Reservation r order by r.startTime desc", Reservation.class).getResultList();
    }

    public List<SpotView> getSpotViews() {
        Map<Long, ParkingSession> active = new HashMap<>();
        for (ParkingSession s : getActiveSessions()) active.put(s.getSpot().getId(), s);
        Set<Long> reserved = new HashSet<>();
        Instant now = Instant.now();
        for (Reservation r : getReservations())
            if (!r.isCancelled() && r.getEndTime().isAfter(now) && !r.getStartTime().isAfter(now))
                reserved.add(r.getSpot().getId());
        List<SpotView> views = new ArrayList<>();
        for (ParkingSpot spot : em.createQuery("select s from ParkingSpot s order by s.code", ParkingSpot.class).getResultList()) {
            ParkingSession session = active.get(spot.getId());
            String status = session != null ? "OCCUPIED" : reserved.contains(spot.getId()) ? "RESERVED" : "AVAILABLE";
            views.add(new SpotView(spot, status, session == null ? "" : session.getVehicle().getPlateNumber()));
        }
        return views;
    }

    public Reservation reserve(Long vehicleId, Long spotId, int minutes) {
        if (minutes <= 0) throw new IllegalArgumentException("Duration must be positive.");
        Vehicle vehicle = require(Vehicle.class, vehicleId);
        ParkingSpot spot = require(ParkingSpot.class, spotId);
        if (getSpotViews().stream().noneMatch(s -> s.getSpot().getId().equals(spotId) && s.isAvailable()))
            throw new IllegalArgumentException("Spot is unavailable.");
        Instant now = Instant.now();
        Reservation reservation = new Reservation(vehicle, spot, now, now.plusSeconds(minutes * 60L));
        em.persist(reservation);
        return reservation;
    }

    public void cancelReservation(Long id) { require(Reservation.class, id).cancel(); }

    public ParkingSession checkIn(Long vehicleId, Long spotId) {
        Vehicle vehicle = require(Vehicle.class, vehicleId);
        ParkingSpot spot = require(ParkingSpot.class, spotId);
        for (ParkingSession s : getActiveSessions())
            if (s.getVehicle().getId().equals(vehicleId) || s.getSpot().getId().equals(spotId))
                throw new IllegalArgumentException("Vehicle or spot is already parked.");
        Instant now = Instant.now();
        for (Reservation r : getReservations()) {
            if (!r.isCancelled() && r.getSpot().getId().equals(spotId) && r.getEndTime().isAfter(now)) {
                if (!r.getVehicle().getId().equals(vehicleId)) throw new IllegalArgumentException("Spot is reserved.");
                r.cancel();
            }
        }
        ParkingSession session = new ParkingSession(vehicle, spot, now);
        em.persist(session);
        return session;
    }

    public BigDecimal checkOut(Long id) {
        ParkingSession session = require(ParkingSession.class, id);
        if (!session.isActive()) throw new IllegalArgumentException("Session is already closed.");
        Instant now = Instant.now();
        long seconds = Math.max(1, Duration.between(session.getEntryTime(), now).getSeconds());
        BigDecimal fee = session.getHourlyRate().multiply(BigDecimal.valueOf(seconds))
            .divide(BigDecimal.valueOf(3600), 3, RoundingMode.HALF_UP);
        session.close(now, fee);
        return fee;
    }

    public List<ParkingSession> getHistory(String query) {
        String q = "%" + (query == null ? "" : query.trim().toLowerCase(Locale.ROOT)) + "%";
        return em.createQuery("select s from ParkingSession s where s.exitTime is not null and lower(s.vehicle.plateNumber) like :q order by s.exitTime desc", ParkingSession.class)
            .setParameter("q", q).getResultList();
    }

    public BigDecimal getTodayRevenue() {
        Instant start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant();
        return em.createQuery("select sum(s.fee) from ParkingSession s where s.exitTime >= :start", BigDecimal.class)
            .setParameter("start", start).getSingleResultOptional().orElse(BigDecimal.ZERO);
    }
}
