package com.codeline.parking.controller;

import com.codeline.parking.service.ParkingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;

@Controller
public class ParkingController {
    private final ParkingService service;

    public ParkingController(ParkingService service) { this.service = service; }

    @GetMapping("/parking")
    public String parking(@RequestParam(required = false) Long spotId,
                          @RequestParam(required = false) Long vehicleId, Model model) {
        model.addAttribute("vehicles", service.findVehicles(""));
        model.addAttribute("spots", service.getSpotViews().stream().filter(s -> !s.getStatus().equals("OCCUPIED")).toList());
        model.addAttribute("sessions", service.getActiveSessions());
        model.addAttribute("selectedSpot", spotId);
        model.addAttribute("selectedVehicle", vehicleId);
        return "parking";
    }

    @PostMapping("/parking/check-in")
    public String checkIn(@RequestParam Long vehicleId, @RequestParam Long spotId, RedirectAttributes redirect) {
        try {
            service.checkIn(vehicleId, spotId);
            redirect.addFlashAttribute("success", "Vehicle checked in.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/parking";
    }

    @PostMapping("/parking/{id}/check-out")
    public String checkOut(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            BigDecimal fee = service.checkOut(id);
            redirect.addFlashAttribute("success", "Vehicle checked out. Fee: " + fee.toPlainString() + " OMR.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/parking";
    }

    @GetMapping("/history")
    public String history(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("sessions", service.getHistory(q));
        model.addAttribute("q", q);
        model.addAttribute("revenue", service.getTodayRevenue());
        return "history";
    }
}
