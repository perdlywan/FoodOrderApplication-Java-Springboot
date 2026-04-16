package com.example.FoodOrderApplication.dto.request.auth;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RegisterRequestDTO {
    @Email(message = "Format email tidak valid")
    @NotBlank(message = "Email tidak boleh kosong")
    private String email;

    @NotBlank(message = "Username tidak boleh kosong")
    private String username;

    @NotBlank(message = "Password tidak boleh kosong")
    @Size(min = 8, message = "Minimal 8 karakter")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$",
            message = "Password minimal 8 karakter, harus mengandung huruf kecil, huruf besar, angka, dan simbol"
    )
    private String password;

    @NotBlank(message = "Name tidak boleh kosong")
    private String name;

    @Pattern(regexp = "^[0-9]+$", message = "Nomor HP hanya boleh angka")
    private String phone;
}