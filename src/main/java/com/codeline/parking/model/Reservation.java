package com.codeline.parking.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(optional = false)
    @JoinColumn(name = "spot_id", nullable = false)
    private ParkingSpot spot;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    public Reservation() { }

    public Reservation(Vehicle vehicle, ParkingSpot spot, Instant createdAt, Instant expiresAt) {
        this.vehicle = vehicle;
        this.spot = spot;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.status = ReservationStatus.RESERVED;
    }

    public Long getId() { return id; }
    public Vehicle getVehicle() { return vehicle; }
    public ParkingSpot getSpot() { return spot; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
    public boolean isActive(Instant now) {
        return status == ReservationStatus.RESERVED && expiresAt.isAfter(now);
    }
    public String displayStatus(Instant now) {
        if (status == ReservationStatus.RESERVED && !expiresAt.isAfter(now)) {
            return "EXPIRED";
        }
        return status.name();
    }
}
