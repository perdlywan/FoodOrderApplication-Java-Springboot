package com.example.FoodOrderApplication.dto.request.cart;

import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class UpdateCartRequestDTO {
    @Positive(message = "Quantity minimal 1")
    private Integer quantity;
}
