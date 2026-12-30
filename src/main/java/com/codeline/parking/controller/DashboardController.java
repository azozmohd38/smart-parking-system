package com.codeline.parking.controller;

import com.codeline.parking.dto.SpotView;
import com.codeline.parking.service.ParkingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller
public class DashboardController {
    private final ParkingService service;

    public DashboardController(ParkingService service) { this.service = service; }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        List<SpotView> spots = service.getSpotViews();
        model.addAttribute("spots", spots);
        model.addAttribute("total", spots.size());
        model.addAttribute("available", spots.stream().filter(SpotView::isAvailable).count());
        model.addAttribute("occupied", spots.stream().filter(s -> s.getStatus().equals("OCCUPIED")).count());
        model.addAttribute("reserved", spots.stream().filter(s -> s.getStatus().equals("RESERVED")).count());
        model.addAttribute("revenue", service.getTodayRevenue());
        model.addAttribute("activeSessions", service.getActiveSessions());
        return "dashboard";
    }
}
