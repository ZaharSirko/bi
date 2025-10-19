package com.example.demo.repository;

import com.example.demo.model.SalesData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;


public interface SalesRepository extends JpaRepository<SalesData, Long> {
    @Query("SELECT SUM(s.amount) FROM SalesData s WHERE s.saleDate BETWEEN :start AND :end")
    Double findTotalRevenueByPeriod(@Param("start") LocalDate start,
                                    @Param("end") LocalDate end);

    @Query("SELECT s.region, SUM(s.amount) FROM SalesData s GROUP BY s.region")
    List<Object[]> findRevenueByRegion();

    @Query("SELECT s.region, SUM(s.amount) FROM SalesData s WHERE EXTRACT(YEAR FROM s.saleDate) = :year GROUP BY s.region")
    List<Object[]> findRevenueByRegionForYear(@Param("year") int year);

    @Query("SELECT s.product, SUM(s.amount) FROM SalesData s GROUP BY s.product")
    List<Object[]> findRevenueByProduct();

    @Query("SELECT s.product, SUM(s.amount) FROM SalesData s WHERE EXTRACT(YEAR FROM s.saleDate) = :year GROUP BY s.product")
    List<Object[]> findRevenueByProductForYear(@Param("year") int year);

    @Query("SELECT EXTRACT(MONTH FROM s.saleDate), SUM(s.amount) " +
            "FROM SalesData s WHERE EXTRACT(YEAR FROM s.saleDate) = :year " +
            "GROUP BY EXTRACT(MONTH FROM s.saleDate) " +
            "ORDER BY EXTRACT(MONTH FROM s.saleDate)")
    List<Object[]> findMonthlyRevenue(@Param("year") int year);


    @Query("SELECT s FROM SalesData s ORDER BY s.saleDate DESC LIMIT :limit")
    List<SalesData> findRecentSalesWithLimit(@Param("limit") int limit);

    @Query("SELECT s FROM SalesData s WHERE s.saleDate BETWEEN :start AND :end ORDER BY s.saleDate DESC")
    List<SalesData> findSalesByDateRange(@Param("start") LocalDate start,
                                         @Param("end") LocalDate end);
}