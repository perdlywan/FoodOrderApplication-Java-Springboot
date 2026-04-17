package com.example.FoodOrderApplication.dto.request.order;

import com.example.FoodOrderApplication.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateOrderStatusRequestDTO {
    private OrderStatus status;
}
