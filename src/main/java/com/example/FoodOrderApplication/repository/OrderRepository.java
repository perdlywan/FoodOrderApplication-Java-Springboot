package com.example.FoodOrderApplication.repository;

import com.example.FoodOrderApplication.entity.Cart;
import com.example.FoodOrderApplication.entity.Order;
import com.example.FoodOrderApplication.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findById(Long id);

    List<Order> findAll();

    Page<Order> findByCustomerId(Long id, Pageable pageable);
}
