package com.example.FoodOrderApplication.dto.request.cart;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class AddCartRequestDTO {
    @NotNull(message = "Menu id tidak boleh kosong")
    private Long menuId;

    @Positive(message = "Quantity minimal 1")
    private Integer quantity;
}
