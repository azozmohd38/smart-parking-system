package com.codeline.parking.config;

import com.codeline.parking.model.*;
import com.codeline.parking.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class SampleDataConfig {
    @Bean
    CommandLineRunner loadSampleData(ParkingSpotRepository spots, VehicleRepository vehicles,
                                     ParkingSessionRepository sessions, ReservationRepository reservations) {
        return args -> {
            if (spots.count() != 0 || vehicles.count() != 0) return;
            List<ParkingSpot> sample = new ArrayList<>();
            for (int i = 1; i <= 20; i++) {
                sample.add(spots.save(new ParkingSpot(String.format("P%02d", i),
                        i <= 10 ? "Zone A" : "Zone B", new BigDecimal(i <= 10 ? "0.500" : "0.750"))));
            }
            Vehicle first = vehicles.save(new Vehicle("1234 AB", "Ahmed", "Toyota Camry"));
            Vehicle second = vehicles.save(new Vehicle("5678 CD", "Salim", "Nissan Altima"));
            Vehicle third = vehicles.save(new Vehicle("9012 EF", "Mariam", "Honda Civic"));
            vehicles.save(new Vehicle("3456 GH", "Fatma", "Toyota Corolla"));
            Instant now = Instant.now();
            sessions.save(new ParkingSession(first, sample.get(1), now.minus(35, ChronoUnit.MINUTES)));
            sessions.save(new ParkingSession(second, sample.get(9), now.minus(75, ChronoUnit.MINUTES)));
            reservations.save(new Reservation(third, sample.get(5), now, now.plus(60, ChronoUnit.MINUTES)));
        };
    }
}
