package com.example.demo.service;

import com.example.demo.model.KPI;
import com.example.demo.model.SalesData;
import com.example.demo.repository.SalesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BusinessIntelligenceService {

    private final SalesRepository salesRepository;

    public KPI calculateKPIs() {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate lastMonthStart = monthStart.minusMonths(1);
        LocalDate lastMonthEnd = monthStart.minusDays(1);

        Double currentMonthRevenue = salesRepository
                .findTotalRevenueByPeriod(monthStart, today) != null ?
                salesRepository.findTotalRevenueByPeriod(monthStart, today) : 0.0;
        Double lastMonthRevenue = salesRepository
                .findTotalRevenueByPeriod(lastMonthStart, lastMonthEnd) != null ?
                salesRepository.findTotalRevenueByPeriod(lastMonthStart, lastMonthEnd) : 0.0;

        KPI kpi = new KPI();
        kpi.setTotalRevenue(currentMonthRevenue);
        kpi.setGrowthRate(calculateGrowthRate(currentMonthRevenue, lastMonthRevenue));
        kpi.setTotalTransactions(getTotalTransactions());

        return kpi;
    }

    public Map<String, Double> getRevenueByRegion(Integer year) {
        try {
            List<Object[]> results = (year == null) ?
                    salesRepository.findRevenueByRegion() :
                    salesRepository.findRevenueByRegionForYear(year);
            return results.stream()
                    .collect(Collectors.toMap(
                            obj -> (String) obj[0],
                            obj -> (Double) obj[1]
                    ));
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    public Map<String, Double> getRevenueByProduct(Integer year) {
        try {
            List<Object[]> results = (year == null) ?
                    salesRepository.findRevenueByProduct() :
                    salesRepository.findRevenueByProductForYear(year);
            return results.stream()
                    .collect(Collectors.toMap(
                            obj -> (String) obj[0],
                            obj -> (Double) obj[1]
                    ));
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    public Map<String, Double> getMonthlyTrend(int year) {
        try {
            List<Object[]> results = salesRepository.findMonthlyRevenue(year);
            Map<String, Double> monthlyData = new LinkedHashMap<>();


            for (int month = 1; month <= 12; month++) {
                monthlyData.put(getMonthName(month), 0.0);
            }

            for (Object[] result : results) {
                Integer month = ((Number) result[0]).intValue();
                Double amount = (Double) result[1];
                monthlyData.put(getMonthName(month), amount);
            }

            return monthlyData;
        } catch (Exception e) {
            return createEmptyMonthlyData();
        }
    }


    public List<SalesData> getRecentSales(int limit) {
        try {
            return salesRepository.findRecentSalesWithLimit(limit);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public Map<String, Object> getSalesStatistics() {
        Map<String, Object> stats = new HashMap<>();

        try {
            LocalDate lastMonth = LocalDate.now().minusMonths(1);
            List<SalesData> lastMonthSales = salesRepository.findSalesByDateRange(
                    lastMonth.withDayOfMonth(1),
                    LocalDate.now()
            );

            stats.put("recentSalesCount", lastMonthSales.size());
            stats.put("topProduct", findTopProduct(lastMonthSales));
            stats.put("topRegion", findTopRegion(lastMonthSales));

        } catch (Exception e) {
        }

        return stats;
    }

    private String findTopProduct(List<SalesData> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(SalesData::getProduct,
                        Collectors.summingDouble(SalesData::getAmount)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    private String findTopRegion(List<SalesData> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(SalesData::getRegion,
                        Collectors.summingDouble(SalesData::getAmount)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }


    private String getMonthName(int month) {
        String[] monthNames = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        return monthNames[month - 1];
    }

    private Map<String, Double> createEmptyMonthlyData() {
        Map<String, Double> emptyData = new LinkedHashMap<>();
        for (int month = 1; month <= 12; month++) {
            emptyData.put(getMonthName(month), 0.0);
        }
        return emptyData;
    }

    private Integer getTotalTransactions() {
        try {
            return Math.toIntExact(salesRepository.count());
        } catch (Exception e) {
            return 0;
        }
    }

    private Double calculateGrowthRate(Double current, Double previous) {
        if (previous == null || previous == 0) return 0.0;
        return ((current - previous) / previous) * 100;
    }
}
