package com.example.FoodOrderApplication.dto.request.cart;

import lombok.Data;

import java.util.List;

@Data
public class CheckoutRequestDTO {
    private List<Long> cartIds;
    private String note;
}
