package com.example.FoodOrderApplication.service;

import com.example.FoodOrderApplication.dto.request.user.AddUserRequestDTO;
import com.example.FoodOrderApplication.entity.User;
import com.example.FoodOrderApplication.enums.Role;
import com.example.FoodOrderApplication.exception.custom.BusinessException;
import com.example.FoodOrderApplication.repository.UserRepository;
import com.example.FoodOrderApplication.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    @PreAuthorize("hasRole('ADMIN')")
    public User addUser(AddUserRequestDTO request) {
        Optional<User> checkUsername = userRepository.findByUsernameAndIsDeleted(request.getUsername(), false);

        if(checkUsername.isPresent()){
            throw new BusinessException("Username sudah terdaftar");
        }

        if(request.getEmail() != null){
            Optional<User> checkUserEmail = userRepository.findByEmailAndIsDeleted(request.getEmail(), false);

            if(checkUserEmail.isPresent()){
                throw new BusinessException("Email sudah terdaftar");
            }
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setRole(Role.ADMIN);

        return userRepository.save(user);
    }

}
