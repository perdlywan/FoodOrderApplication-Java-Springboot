package com.example.FoodOrderApplication.service;

import com.example.FoodOrderApplication.dto.request.auth.LoginRequestDTO;
import com.example.FoodOrderApplication.dto.request.auth.RegisterRequestDTO;
import com.example.FoodOrderApplication.entity.Customer;
import com.example.FoodOrderApplication.entity.User;
import com.example.FoodOrderApplication.enums.Role;
import com.example.FoodOrderApplication.exception.custom.BusinessException;
import com.example.FoodOrderApplication.exception.custom.DataNotFoundException;
import com.example.FoodOrderApplication.repository.CustomerRepository;
import com.example.FoodOrderApplication.repository.UserRepository;
import com.example.FoodOrderApplication.security.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public Customer register(RegisterRequestDTO request){
        Optional<User> checkUserName = userRepository.findByUsernameAndIsDeleted(request.getUsername(), false);

        if(checkUserName.isPresent()){
            throw new BusinessException("Username sudah terdaftar");
        }

        Optional<User> checkUserEmail = userRepository.findByEmailAndIsDeleted(request.getEmail(), false);

        if(checkUserEmail.isPresent()){
            throw new BusinessException("Email sudah terdaftar");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CUSTOMER);

        Customer customer = new Customer();
        customer.setUser(user);
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());

        userRepository.save(user);
        return customerRepository.save(customer);
    }

    public String login(LoginRequestDTO request){
        String identifier = request.getUsername();

        User user = userRepository
                .findByUsernameAndIsDeletedOrEmailAndIsDeleted(identifier,false, identifier, false)
                .orElseThrow(() -> new BusinessException("Username atau password salah!"));

        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            throw new BusinessException("Username atau password salah!");
        }

        return jwtUtil.generateToken(request.getUsername());
    }

    public Customer getCurrentCustomer(){

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository
                .findByUsernameAndIsDeleted(username, false)
                .orElseThrow(() -> new DataNotFoundException("User tidak ditemukan"));

        return customerRepository
                .findByUserIdAndIsDeleted(user.getId(), false)
                .orElseThrow(() -> new DataNotFoundException("Customer tidak ditemukan"));
    }
}
