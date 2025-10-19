package com.example.demo.service;

import com.example.demo.model.SalesData;
import com.example.demo.repository.SalesRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final SalesRepository salesRepository;

    @PostConstruct
    public void init() {

        if (salesRepository.count() == 0) {
            generateSampleData();
        }
    }

    private void generateSampleData() {
        List<SalesData> sampleData = new ArrayList<>();
        String[] products = {"Laptop", "Smartphone", "Tablet", "Monitor", "Keyboard"};
        String[] regions = {"North", "South", "East", "West", "Central"};
        Random random = new Random();

        LocalDate now = LocalDate.now();

        for (int i = 0; i < 100; i++) {
            String product = products[random.nextInt(products.length)];
            String region = regions[random.nextInt(regions.length)];
            Double amount = 500 + random.nextDouble() * 2000;
            Integer quantity = 1 + random.nextInt(10);
            LocalDate saleDate = now.minusDays(random.nextInt(365));

            SalesData sale = SalesData.builder()
                    .product(product)
                    .region(region)
                    .amount(amount)
                    .quantity(quantity)
                    .saleDate(saleDate)
                    .build();
            sampleData.add(sale);
        }

        salesRepository.saveAll(sampleData);
    }

}
