package com.codeline.parking.service;

import com.codeline.parking.model.*;
import com.codeline.parking.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:parkingtest;DB_CLOSE_DELAY=-1", "spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class ParkingServiceTest {
    @Autowired private ParkingService service;
    @Autowired private ParkingSpotRepository spots;
    @Autowired private VehicleRepository vehicles;
    @Autowired private ReservationRepository reservations;
    @Autowired private MockMvc mvc;

    @Test
    void reservationsPreventConflictsAndCheckOutReleasesSpot() {
        ParkingSpot spot = spots.save(new ParkingSpot("TEST-A", "Test", new BigDecimal("0.500")));
        Vehicle vehicle = vehicles.save(new Vehicle("TEST-01", "Owner One", "Car"));
        Vehicle other = vehicles.save(new Vehicle("TEST-02", "Owner Two", "Car"));
        Reservation reservation = service.reserve(vehicle.getId(), spot.getId(), 30);
        assertThrows(IllegalArgumentException.class, () -> service.reserve(other.getId(), spot.getId(), 30));
        assertThrows(IllegalArgumentException.class, () -> service.checkIn(other.getId(), spot.getId()));
        ParkingSession session = service.checkIn(vehicle.getId(), spot.getId());
        assertEquals(ReservationStatus.CHECKED_IN, reservations.findById(reservation.getId()).orElseThrow().getStatus());
        assertThrows(IllegalArgumentException.class, () -> service.checkIn(other.getId(), spot.getId()));
        assertEquals(new BigDecimal("0.500"), service.checkOut(session.getId()));
        assertThrows(IllegalArgumentException.class, () -> service.checkOut(session.getId()));
        assertTrue(service.getSpotViews().stream().anyMatch(s -> s.getSpot().getId().equals(spot.getId()) && s.isAvailable()));
    }

    @Test
    void expiredReservationDoesNotBlockParking() {
        ParkingSpot spot = spots.save(new ParkingSpot("TEST-B", "Test", new BigDecimal("0.750")));
        Vehicle first = vehicles.save(new Vehicle("TEST-03", "Owner Three", "Car"));
        Vehicle second = vehicles.save(new Vehicle("TEST-04", "Owner Four", "Car"));
        Instant now = Instant.now();
        reservations.save(new Reservation(first, spot, now.minusSeconds(3600), now.minusSeconds(60)));
        assertNotNull(service.checkIn(second.getId(), spot.getId()).getId());
    }

    @Test
    void allPagesRender() throws Exception {
        for (String path : new String[]{"/", "/spots", "/vehicles", "/reservations", "/parking", "/history"}) {
            mvc.perform(get(path)).andExpect(status().isOk());
        }
    }
}
