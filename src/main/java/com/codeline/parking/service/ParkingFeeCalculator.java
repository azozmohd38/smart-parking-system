package com.codeline.parking.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;

public final class ParkingFeeCalculator {
    private ParkingFeeCalculator() { }

    // Any started hour is charged in full, with a one-hour minimum.
    public static BigDecimal calculate(Instant entry, Instant exit, BigDecimal hourlyRate) {
        if (entry == null || exit == null || hourlyRate == null ||
                exit.isBefore(entry) || hourlyRate.signum() <= 0) {
            throw new IllegalArgumentException("Invalid parking time or rate.");
        }
        Duration duration = Duration.between(entry, exit);
        long seconds = duration.getSeconds();
        long hours = seconds / 3600;
        if (seconds % 3600 != 0 || duration.getNano() != 0) hours++;
        return hourlyRate.multiply(BigDecimal.valueOf(Math.max(1, hours)))
                .setScale(3, RoundingMode.HALF_UP);
    }
}
