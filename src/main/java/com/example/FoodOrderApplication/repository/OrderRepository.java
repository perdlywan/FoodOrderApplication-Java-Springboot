package com.example.FoodOrderApplication.repository;

import com.example.FoodOrderApplication.entity.Order;
import com.example.FoodOrderApplication.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findById(Long id);

    Optional<Order> findByIdAndStatus(Long id,OrderStatus status);

}
