package com.example.FoodOrderApplication.repository;

import com.example.FoodOrderApplication.entity.Cart;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findById(Long id);

    Page<Cart> findByCustomerId(Long id, Pageable pageable);

    List<Cart> findByIdInAndCustomerId(List<Long> ids, Long customerId);
}
