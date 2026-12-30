package com.codeline.parking.controller;

import com.codeline.parking.dto.SpotView;
import com.codeline.parking.service.ParkingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.Instant;

@Controller
@RequestMapping("/reservations")
public class ReservationController {
    private final ParkingService service;

    public ReservationController(ParkingService service) { this.service = service; }

    @GetMapping
    public String reservations(@RequestParam(required = false) Long spotId, Model model) {
        model.addAttribute("vehicles", service.findVehicles(""));
        model.addAttribute("spots", service.getSpotViews().stream().filter(SpotView::isAvailable).toList());
        model.addAttribute("reservations", service.getReservations());
        model.addAttribute("now", Instant.now());
        model.addAttribute("selectedSpot", spotId);
        return "reservations";
    }

    @PostMapping
    public String reserve(@RequestParam Long vehicleId, @RequestParam Long spotId,
                          @RequestParam int minutes, RedirectAttributes redirect) {
        try {
            service.reserve(vehicleId, spotId, minutes);
            redirect.addFlashAttribute("success", "Parking spot reserved.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservations";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.cancelReservation(id);
            redirect.addFlashAttribute("success", "Reservation cancelled.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservations";
    }
}
