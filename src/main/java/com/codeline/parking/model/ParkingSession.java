package com.codeline.parking.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "parking_sessions")
public class ParkingSession {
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
    private Instant entryTime;

    private Instant exitTime;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal hourlyRate;

    @Column(precision = 14, scale = 3)
    private BigDecimal fee;

    public ParkingSession() { }

    public ParkingSession(Vehicle vehicle, ParkingSpot spot, Instant entryTime) {
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = entryTime;
        this.hourlyRate = spot.getHourlyRate();
    }

    public Long getId() { return id; }
    public Vehicle getVehicle() { return vehicle; }
    public ParkingSpot getSpot() { return spot; }
    public Instant getEntryTime() { return entryTime; }
    public Instant getExitTime() { return exitTime; }
    public BigDecimal getHourlyRate() { return hourlyRate; }
    public BigDecimal getFee() { return fee; }
    public boolean isActive() { return exitTime == null; }
    public void close(Instant exitTime, BigDecimal fee) {
        this.exitTime = exitTime;
        this.fee = fee;
    }
}
