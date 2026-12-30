package com.codeline.parking.controller;

import com.codeline.parking.service.ParkingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vehicles")
public class VehicleController {
    private final ParkingService service;

    public VehicleController(ParkingService service) { this.service = service; }

    @GetMapping
    public String vehicles(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("vehicles", service.findVehicles(q));
        model.addAttribute("q", q);
        return "vehicles";
    }

    @PostMapping
    public String register(@RequestParam String plateNumber, @RequestParam String ownerName,
                           @RequestParam String vehicleModel, RedirectAttributes redirect) {
        try {
            service.registerVehicle(plateNumber, ownerName, vehicleModel);
            redirect.addFlashAttribute("success", "Vehicle registered successfully.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/vehicles";
    }
}
