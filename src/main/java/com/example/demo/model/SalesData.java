package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Entity
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sales_data")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SalesData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    String product;
    String region;
    Double amount;
    Integer quantity;
    LocalDate saleDate;
}