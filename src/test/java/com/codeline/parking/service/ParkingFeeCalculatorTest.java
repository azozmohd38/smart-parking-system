package com.codeline.parking.service;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class ParkingFeeCalculatorTest {
    private final Instant entry = Instant.parse("2026-01-01T08:00:00Z");
    private final BigDecimal rate = new BigDecimal("0.500");

    @Test
    void chargesMinimumOneHour() {
        assertEquals(new BigDecimal("0.500"), ParkingFeeCalculator.calculate(entry, entry, rate));
        assertEquals(new BigDecimal("0.500"), ParkingFeeCalculator.calculate(entry, entry.plusSeconds(20), rate));
    }

    @Test
    void chargesEveryStartedHour() {
        assertEquals(new BigDecimal("0.500"), ParkingFeeCalculator.calculate(entry, entry.plusSeconds(3600), rate));
        assertEquals(new BigDecimal("1.000"), ParkingFeeCalculator.calculate(entry, entry.plusSeconds(3601), rate));
        assertEquals(new BigDecimal("1.000"), ParkingFeeCalculator.calculate(entry, entry.plusSeconds(3600).plusNanos(1), rate));
    }

    @Test
    void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> ParkingFeeCalculator.calculate(entry, entry.minusSeconds(1), rate));
        assertThrows(IllegalArgumentException.class, () -> ParkingFeeCalculator.calculate(entry, entry, BigDecimal.ZERO));
    }
}
