package com.example.FoodOrderApplication.dto.request.category;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddCategoryRequestDTO {
    @NotBlank(message = "Name tidak boleh kosong")
    private String name;
}
