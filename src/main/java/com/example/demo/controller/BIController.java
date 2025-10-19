package com.example.demo.controller;

import com.example.demo.model.KPI;
import com.example.demo.model.SalesData;
import com.example.demo.service.BusinessIntelligenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bi")
@RequiredArgsConstructor
public class BIController {

    private final BusinessIntelligenceService biService;

    @GetMapping("/kpi")
    public ResponseEntity<KPI> getKPIs() {
        return ResponseEntity.ok(biService.calculateKPIs());
    }

    @GetMapping("/revenue/region")
    public ResponseEntity<Map<String, Double>> getRevenueByRegion(@RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(biService.getRevenueByRegion(year));
    }

    @GetMapping("/revenue/product")
    public ResponseEntity<Map<String, Double>> getRevenueByProduct(@RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(biService.getRevenueByProduct(year));
    }

    @GetMapping("/trend/monthly")
    public ResponseEntity<Map<String, Double>> getMonthlyTrend(
            @RequestParam(defaultValue = "2025") int year) {
            Map<String, Double> trendData = biService.getMonthlyTrend(year);
            return ResponseEntity.ok(trendData);
    }

    @GetMapping("/sales/recent")
    public ResponseEntity<List<SalesData>> getRecentSales(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<SalesData> recentSales = biService.getRecentSales(limit);
            return ResponseEntity.ok(recentSales);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/sales/statistics")
    public ResponseEntity<Map<String, Object>> getSalesStatistics() {
        try {
            Map<String, Object> statistics = biService.getSalesStatistics();
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
