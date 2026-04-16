package com.example.FoodOrderApplication.controller;

import com.example.FoodOrderApplication.dto.request.auth.LoginRequestDTO;
import com.example.FoodOrderApplication.dto.request.auth.RegisterRequestDTO;
import com.example.FoodOrderApplication.dto.response.ActionSuccessResponseDTO;
import com.example.FoodOrderApplication.dto.response.auth.LoginResponseDTO;
import com.example.FoodOrderApplication.dto.response.auth.RegisterResponseDTO;
import com.example.FoodOrderApplication.entity.Customer;
import com.example.FoodOrderApplication.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ActionSuccessResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request){
        Customer customer = authService.register(request);

        RegisterResponseDTO registerResponseDTO = new RegisterResponseDTO(
                customer.getUser().getId(),
                customer.getUser().getUsername()
        );

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.CREATED.value(),
                "Register berhasil",
                registerResponseDTO
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ActionSuccessResponseDTO> login(@Valid @RequestBody LoginRequestDTO request){
        String token = authService.login(request);

        LoginResponseDTO loginResponseDTO = new LoginResponseDTO(
                "Bearer",
                token
        );

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.OK.value(),
                "Login berhasil",
                loginResponseDTO
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
