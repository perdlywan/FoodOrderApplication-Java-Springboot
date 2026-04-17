package com.example.FoodOrderApplication.controller;

import com.example.FoodOrderApplication.dto.request.order.UpdateOrderStatusRequestDTO;
import com.example.FoodOrderApplication.dto.response.ActionSuccessResponseDTO;
import com.example.FoodOrderApplication.dto.response.DataPageResponseDTO;
import com.example.FoodOrderApplication.dto.response.cart.CartResponseDTO;
import com.example.FoodOrderApplication.dto.response.menu.MenuResponseDTO;
import com.example.FoodOrderApplication.dto.response.order.OrderDetailResponseDTO;
import com.example.FoodOrderApplication.dto.response.order.OrderResponseDTO;
import com.example.FoodOrderApplication.entity.Cart;
import com.example.FoodOrderApplication.entity.Menu;
import com.example.FoodOrderApplication.entity.Order;
import com.example.FoodOrderApplication.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<DataPageResponseDTO> getMyCarts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit
    ){
        Page<Order> orderPage = orderService.getAllOrders(page, limit);

        List<OrderResponseDTO> orders = orderPage.stream()
            .map(order -> {

                List<OrderDetailResponseDTO> detailsDTO = order.getOrderDetails()
                        .stream()
                        .map(detail -> new OrderDetailResponseDTO(
                                detail.getId(),
                                detail.getMenu().getId(),
                                detail.getMenuName(),
                                detail.getPrice(),
                                detail.getQuantity(),
                                detail.getSubTotal()
                        ))
                        .toList();

                return new OrderResponseDTO(
                        order.getId(),
                        order.getCustomer().getId(),
                        order.getOrderDate(),
                        order.getTotalQuantity(),
                        order.getTotalAmount(),
                        order.getNote(),
                        order.getStatus(),
                        detailsDTO
                );
            })
            .toList();

        Map<String, Object> pagination = new HashMap<>();
        pagination.put("current_page", orderPage.getNumber() + 1);
        pagination.put("total_pages", orderPage.getTotalPages());
        pagination.put("total_items", orderPage.getTotalElements());

        DataPageResponseDTO response = new DataPageResponseDTO(
                HttpStatus.OK.value(),
                orders,
                pagination
        );

        return  ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("my-orders")
    public ResponseEntity<DataPageResponseDTO> getMyOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit
    ){
        Page<Order> orderPage = orderService.getMyOrders(page, limit);

        List<OrderResponseDTO> orders = orderPage.stream()
                .map(order -> {

                    List<OrderDetailResponseDTO> detailsDTO = order.getOrderDetails()
                            .stream()
                            .map(detail -> new OrderDetailResponseDTO(
                                    detail.getId(),
                                    detail.getMenu().getId(),
                                    detail.getMenuName(),
                                    detail.getPrice(),
                                    detail.getQuantity(),
                                    detail.getSubTotal()
                            ))
                            .toList();

                    return new OrderResponseDTO(
                            order.getId(),
                            order.getCustomer().getId(),
                            order.getOrderDate(),
                            order.getTotalQuantity(),
                            order.getTotalAmount(),
                            order.getNote(),
                            order.getStatus(),
                            detailsDTO
                    );
                })
                .toList();

        Map<String, Object> pagination = new HashMap<>();
        pagination.put("current_page", orderPage.getNumber() + 1);
        pagination.put("total_pages", orderPage.getTotalPages());
        pagination.put("total_items", orderPage.getTotalElements());

        DataPageResponseDTO response = new DataPageResponseDTO(
                HttpStatus.OK.value(),
                orders,
                pagination
        );

        return  ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActionSuccessResponseDTO> updateOrder(@PathVariable("id") Long id, @Valid @RequestBody UpdateOrderStatusRequestDTO request){
        Order order = orderService.updateOrderStatus(id, request);

        List<OrderDetailResponseDTO> detailsDTO = order.getOrderDetails().stream()
                .map(detail -> new OrderDetailResponseDTO(
                        detail.getId(),
                        detail.getMenu().getId(),
                        detail.getMenuName(),
                        detail.getPrice(),
                        detail.getQuantity(),
                        detail.getSubTotal()
                ))
                .collect(Collectors.toList());

        OrderResponseDTO orderResponseDTO = new OrderResponseDTO(
                order.getId(),
                order.getCustomer().getId(),
                order.getOrderDate(),
                order.getTotalQuantity(),
                order.getTotalAmount(),
                order.getNote(),
                order.getStatus(),
                detailsDTO
        );

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.OK.value(),
                "Order berhasil diupdate",
                orderResponseDTO
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("cancell/{id}")
    public ResponseEntity<ActionSuccessResponseDTO> cancelOrder(@PathVariable("id") Long id){
        Order order = orderService.cancellOrder(id);

        List<OrderDetailResponseDTO> detailsDTO = order.getOrderDetails().stream()
                .map(detail -> new OrderDetailResponseDTO(
                        detail.getId(),
                        detail.getMenu().getId(),
                        detail.getMenuName(),
                        detail.getPrice(),
                        detail.getQuantity(),
                        detail.getSubTotal()
                ))
                .collect(Collectors.toList());

        OrderResponseDTO orderResponseDTO = new OrderResponseDTO(
                order.getId(),
                order.getCustomer().getId(),
                order.getOrderDate(),
                order.getTotalQuantity(),
                order.getTotalAmount(),
                order.getNote(),
                order.getStatus(),
                detailsDTO
        );

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.OK.value(),
                "Order berhasil dibatalkan",
                orderResponseDTO
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

}
