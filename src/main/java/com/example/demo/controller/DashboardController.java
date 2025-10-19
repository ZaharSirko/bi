package com.example.demo.controller;

import com.example.demo.service.BusinessIntelligenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final BusinessIntelligenceService biService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("kpi", biService.calculateKPIs());
        model.addAttribute("recentSales", biService.getRecentSales(5));
        model.addAttribute("salesStatistics", biService.getSalesStatistics());
        return "dashboard";
    }
}
