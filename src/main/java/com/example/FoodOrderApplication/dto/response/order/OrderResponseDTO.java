package com.example.FoodOrderApplication.dto.response.order;

import com.example.FoodOrderApplication.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class OrderResponseDTO {
    private Long id;
    private Long customerId;
    private LocalDateTime orderDate;
    private Integer totalQuantity;
    private BigDecimal totalAmount;
    private String note;
    private OrderStatus status;
    private Object orderDetail;
}

