package com.example.FoodOrderApplication.repository;

import com.example.FoodOrderApplication.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByIdAndIsDeleted(Long id, Boolean isDeleted);

    Optional<Customer> findByUserIdAndIsDeleted(Long id, Boolean isDeleted);
}
