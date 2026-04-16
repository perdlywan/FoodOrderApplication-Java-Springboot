package com.example.FoodOrderApplication.service;

import com.example.FoodOrderApplication.dto.request.cart.AddCartRequestDTO;
import com.example.FoodOrderApplication.dto.request.cart.CheckoutRequestDTO;
import com.example.FoodOrderApplication.dto.request.cart.UpdateCartRequestDTO;
import com.example.FoodOrderApplication.entity.*;
import com.example.FoodOrderApplication.enums.OrderStatus;
import com.example.FoodOrderApplication.exception.custom.BusinessException;
import com.example.FoodOrderApplication.exception.custom.DataNotFoundException;
import com.example.FoodOrderApplication.repository.CartRepository;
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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final MenuRepository menuRepository;
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final AuthService authService;

    @PreAuthorize("hasRole('CUSTOMER')")
    public Page<Cart> getMyCarts(int page, int limit){
        if(page < 1) page = 1;
        if(limit > 100) limit = 100;

        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());

        Customer customer = authService.getCurrentCustomer();
        return cartRepository.findByCustomerId(customer.getId(), pageable);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional
    public Cart addCart(AddCartRequestDTO request){
        Customer customer = authService.getCurrentCustomer();

        Menu menu = menuRepository.findByIdAndIsDeleted(request.getMenuId(), false)
                .orElseThrow(() -> new DataNotFoundException("menu_id " + request.getMenuId() + " tidak tersedia"));

        if(request.getQuantity() > menu.getStock()){
            throw new BusinessException("Stok tidak cukup");
        }

        Cart cart = new Cart();
        cart.setCustomer(customer);
        cart.setMenu(menu);
        cart.setQuantity(request.getQuantity());
        return cartRepository.save(cart);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional
    public Cart updateCart(Long id, UpdateCartRequestDTO request){
        Customer customer = authService.getCurrentCustomer();

        Cart cart = cartRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Cart tidak ditemukan"));

        if(!customer.getId().equals(cart.getCustomer().getId())){
            throw new BusinessException("Cart bukan punya anda");
        }

        Menu menu = menuRepository.findByIdAndIsDeleted(cart.getMenu().getId(), false)
                .orElseThrow(() -> new DataNotFoundException("menu_id " + cart.getMenu().getId() + " tidak tersedia"));

        if(request.getQuantity() > menu.getStock()){
            throw new BusinessException("Stok tidak cukup");
        }

        cart.setQuantity(request.getQuantity());
        return cartRepository.save(cart);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional
    public Cart deleteCart(Long id){
        Customer customer = authService.getCurrentCustomer();

        Cart cart = cartRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Cart tidak ditemukan"));

        if(!customer.getId().equals(cart.getCustomer().getId())){
            throw new BusinessException("Cart bukan punya anda");
        }

        cartRepository.delete(cart);
        return cart;
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional
    public Order checkout(CheckoutRequestDTO request){
        Customer customer = authService.getCurrentCustomer();

        List<Cart> carts = cartRepository.findByIdInAndCustomerId(request.getCartIds(), customer.getId());

        if(carts.isEmpty()){
            throw new BusinessException("Cart tidak ditemukan");
        }

        if(carts.size() != request.getCartIds().size()){
            throw new BusinessException("Ada cart yang bukan milik anda / tidak ditemukan");
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.NEW);
        order.setNote(request.getNote());

        int totalQty = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        List<OrderDetail> details = new ArrayList<>();
        for (Cart cart : carts) {

            Menu menu = menuRepository.findByIdForUpdate(cart.getMenu().getId());
            int qty = cart.getQuantity();

            if(qty > menu.getStock()){
                throw new BusinessException("Stok tidak cukup");
            }

            menu.setStock(menu.getStock() - qty);

            BigDecimal price = menu.getPrice();
            BigDecimal subTotal = price.multiply(BigDecimal.valueOf(qty));

            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setMenu(menu);
            detail.setMenuName(menu.getName());
            detail.setPrice(price);
            detail.setQuantity(qty);
            detail.setSubTotal(subTotal);

            totalQty += qty;
            totalAmount = totalAmount.add(subTotal);

            details.add(detail);
        }

        order.setTotalQuantity(totalQty);
        order.setTotalAmount(totalAmount);
        order = orderRepository.save(order);
        orderDetailRepository.saveAll(details);

        cartRepository.deleteAll(carts);

        return order;
    }
}
