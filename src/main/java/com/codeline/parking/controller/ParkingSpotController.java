package com.codeline.parking.controller;

import com.codeline.parking.service.ParkingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;

@Controller
@RequestMapping("/spots")
public class ParkingSpotController {
    private final ParkingService service;

    public ParkingSpotController(ParkingService service) { this.service = service; }

    @GetMapping
    public String spots(Model model) {
        model.addAttribute("spots", service.getSpotViews());
        return "spots";
    }

    @PostMapping
    public String add(@RequestParam String code, @RequestParam String zone,
                      @RequestParam BigDecimal hourlyRate, RedirectAttributes redirect) {
        try {
            service.addSpot(code, zone, hourlyRate);
            redirect.addFlashAttribute("success", "Parking spot added.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/spots";
    }
}
