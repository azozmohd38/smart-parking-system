package com.codeline.parking.dto;

import com.codeline.parking.model.ParkingSpot;

public class SpotView {
    private final ParkingSpot spot;
    private final String status;
    private final String plate;

    public SpotView(ParkingSpot spot, String status, String plate) {
        this.spot = spot;
        this.status = status;
        this.plate = plate;
    }

    public ParkingSpot getSpot() { return spot; }
    public String getStatus() { return status; }
    public String getPlate() { return plate; }
    public boolean isAvailable() { return "AVAILABLE".equals(status); }
}
