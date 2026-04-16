package com.example.FoodOrderApplication.repository;

import com.example.FoodOrderApplication.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByNameAndIsDeleted(String name, Boolean isDeleted);

    Optional<Category> findByIdAndIsDeleted(Long id, Boolean isDeleted);

    Page<Category> findByIsDeleted(Boolean isDeleted, Pageable pageable);
}
