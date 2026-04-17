package com.example.FoodOrderApplication.repository;

import com.example.FoodOrderApplication.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ReportRepository extends JpaRepository<Order, Long> {
    @Query(value = "SELECT DATE(order_date) AS tanggal, COUNT(id), SUM(total_amount) FROM orders " +
            "WHERE status NOT IN ('REJECTED', 'CANCELLED') GROUP BY DATE(order_date)", nativeQuery = true)
    List<Object[]> getFullSalesReport();

    @Query(value = "SELECT DATE(order_date) AS tanggal, COUNT(id), SUM(total_amount) FROM orders " +
            "WHERE status NOT IN ('REJECTED', 'CANCELLED') AND DATE(order_date) BETWEEN :start AND :end GROUP BY DATE(order_date)", nativeQuery = true)
    List<Object[]> getSalesReportByDate(LocalDate start, LocalDate end);

    @Query(value = "SELECT \n" +
            "m.name,\n" +
            "SUM(od.quantity) AS total_terjual\n" +
            "FROM order_details od\n" +
            "JOIN menus m ON m.id = od.menu_id\n" +
            "JOIN orders o ON o.id = od.order_id\n" +
            "WHERE o.status NOT IN ('REJECTED', 'CANCELLED')\n" +
            "GROUP BY m.name\n" +
            "ORDER BY total_terjual DESC", nativeQuery = true)
    List<Object[]> getFullTopMenuReport();


    @Query(value = "SELECT \n" +
            "m.name,\n" +
            "SUM(od.quantity) AS total_terjual\n" +
            "FROM order_details od\n" +
            "JOIN menus m ON m.id = od.menu_id\n" +
            "JOIN orders o ON o.id = od.order_id\n" +
            "WHERE o.status NOT IN ('REJECTED', 'CANCELLED')\n" +
            "AND DATE(o.order_date) BETWEEN :start AND :end\n" +
            "GROUP BY m.name\n" +
            "ORDER BY total_terjual DESC", nativeQuery = true)
    List<Object[]> getTopMenuReportByDate(LocalDate start, LocalDate end);
}
