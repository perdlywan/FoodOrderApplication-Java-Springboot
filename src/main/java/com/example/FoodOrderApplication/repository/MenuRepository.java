package com.example.FoodOrderApplication.repository;

import com.example.FoodOrderApplication.entity.Menu;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MenuRepository extends JpaRepository<Menu, Long> {
    Optional<Menu> findByNameAndIsDeleted(String name, Boolean isDeleted);

    Optional<Menu> findByIdAndIsDeleted(Long id, Boolean isDeleted);

    Page<Menu> findByIsDeleted(Boolean isDeleted, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Menu m WHERE m.id = :id")
    Menu findByIdForUpdate(Long id);
}
