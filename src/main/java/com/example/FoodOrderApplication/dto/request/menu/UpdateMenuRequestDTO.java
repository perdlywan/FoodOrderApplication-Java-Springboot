package com.example.FoodOrderApplication.dto.request.menu;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateMenuRequestDTO {
    private Long categoryId;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private String description;
}
