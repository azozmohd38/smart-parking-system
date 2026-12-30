package com.codeline.parking.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "parking_spots")
public class ParkingSpot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 16)
    private String code;

    @Column(nullable = false, length = 40)
    private String zone;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal hourlyRate;

    public ParkingSpot() { }

    public ParkingSpot(String code, String zone, BigDecimal hourlyRate) {
        this.code = code;
        this.zone = zone;
        this.hourlyRate = hourlyRate;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public BigDecimal getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(BigDecimal hourlyRate) { this.hourlyRate = hourlyRate; }
}
