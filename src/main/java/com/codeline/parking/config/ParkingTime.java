package com.codeline.parking.config;

import org.springframework.stereotype.Component;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Component
public class ParkingTime {
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")
            .withZone(ZoneId.of("Asia/Muscat"));

    public String format(Instant instant) {
        return instant == null ? "—" : formatter.format(instant);
    }
}
