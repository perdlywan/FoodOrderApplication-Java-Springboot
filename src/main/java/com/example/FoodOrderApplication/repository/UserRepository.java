package com.example.FoodOrderApplication.repository;

import com.example.FoodOrderApplication.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsernameAndIsDeleted(String username, Boolean isDeleted);

    Optional<User> findByEmailAndIsDeleted(String email, Boolean isDeleted);

    Optional<User> findByUsernameAndIsDeletedOrEmailAndIsDeleted(
            String username,
            Boolean isDeleted,
            String email,
            Boolean isDeleted2
    );
}
