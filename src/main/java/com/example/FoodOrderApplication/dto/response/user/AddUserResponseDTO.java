package com.example.FoodOrderApplication.dto.response.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddUserResponseDTO {
    private Long id;
    private String username;
}

