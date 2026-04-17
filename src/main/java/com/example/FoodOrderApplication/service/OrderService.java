package com.example.FoodOrderApplication.service;

import com.example.FoodOrderApplication.dto.request.order.UpdateOrderStatusRequestDTO;
import com.example.FoodOrderApplication.entity.Cart;
import com.example.FoodOrderApplication.entity.Customer;
import com.example.FoodOrderApplication.entity.Order;
import com.example.FoodOrderApplication.entity.OrderDetail;
import com.example.FoodOrderApplication.enums.OrderStatus;
import com.example.FoodOrderApplication.exception.custom.BusinessException;
import com.example.FoodOrderApplication.exception.custom.DataNotFoundException;
import com.example.FoodOrderApplication.repository.MenuRepository;
import com.example.FoodOrderApplication.repository.OrderDetailRepository;
import com.example.FoodOrderApplication.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final MenuRepository menuRepository;
    private final AuthService authService;

    @PreAuthorize("hasRole('ADMIN')")
    public Page<Order> getAllOrders(int page, int limit){
        if(page < 1) page = 1;
        if(limit > 100) limit = 100;

        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());

        return orderRepository.findAll(pageable);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    public Page<Order> getMyOrders(int page, int limit){
        if(page < 1) page = 1;
        if(limit > 100) limit = 100;

        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());

        Customer customer = authService.getCurrentCustomer();
        return orderRepository.findByCustomerId(customer.getId(), pageable);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Order updateOrderStatus(Long id, UpdateOrderStatusRequestDTO request){
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Data order tidak ditemukan"));

        if(request.getStatus().equals(OrderStatus.REJECTED) || request.getStatus().equals(OrderStatus.CANCELLED)){
            throw new BusinessException("Status order tidak bisa diupate");
        }

        if(request.getStatus().equals(OrderStatus.REJECTED) || request.getStatus().equals(OrderStatus.CANCELLED)){
            List<OrderDetail> orderDetails = orderDetailRepository.findByOrderId(order.getId());

            for(OrderDetail orderDetailMenu : orderDetails){
                menuRepository.findByIdAndIsDeleted(orderDetailMenu.getMenu().getId(), false)
                    .ifPresent(menu -> {
                        int updatedStock = menu.getStock() - orderDetailMenu.getQuantity();
                        menu.setStock(updatedStock);
                        menuRepository.save(menu);
                    });
            }
        }

        order.setStatus(request.getStatus());
        return orderRepository.save(order);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional
    public Order cancellOrder(Long id){
        Customer customer = authService.getCurrentCustomer();

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Data order tidak ditemukan"));

        if(!customer.getId().equals(order.getCustomer().getId())){
            throw new BusinessException("Bukan data order punya anda");
        }

        if(!order.getStatus().equals(OrderStatus.NEW)){
            throw new BusinessException("Order tidak dapat dibatalkan");
        }

        List<OrderDetail> orderDetails = orderDetailRepository.findByOrderId(order.getId());

        for(OrderDetail orderDetailMenu : orderDetails){
            menuRepository.findByIdAndIsDeleted(orderDetailMenu.getMenu().getId(), false)
                    .ifPresent(menu -> {
                        int updatedStock = menu.getStock() - orderDetailMenu.getQuantity();
                        menu.setStock(updatedStock);
                        menuRepository.save(menu);
                    });
        }

        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }
}
