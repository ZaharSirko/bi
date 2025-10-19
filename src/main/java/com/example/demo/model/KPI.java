package com.example.demo.model;


import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KPI {
    private Double totalRevenue;
    private Double averageSale;
    private Integer totalTransactions;
    private Double growthRate;
}
