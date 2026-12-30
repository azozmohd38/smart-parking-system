package com.codeline.parking.model;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicles")
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 24)
    private String plateNumber;

    @Column(nullable = false, length = 100)
    private String ownerName;

    @Column(nullable = false, length = 80)
    private String vehicleModel;

    public Vehicle() { }

    public Vehicle(String plateNumber, String ownerName, String vehicleModel) {
        this.plateNumber = plateNumber;
        this.ownerName = ownerName;
        this.vehicleModel = vehicleModel;
    }

    public Long getId() { return id; }
    public String getPlateNumber() { return plateNumber; }
    public String getOwnerName() { return ownerName; }
    public String getVehicleModel() { return vehicleModel; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }
}
