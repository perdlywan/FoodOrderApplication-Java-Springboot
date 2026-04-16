package com.example.FoodOrderApplication.controller;

import com.example.FoodOrderApplication.dto.request.cart.AddCartRequestDTO;
import com.example.FoodOrderApplication.dto.request.cart.CheckoutRequestDTO;
import com.example.FoodOrderApplication.dto.request.cart.UpdateCartRequestDTO;
import com.example.FoodOrderApplication.dto.request.category.AddCategoryRequestDTO;
import com.example.FoodOrderApplication.dto.response.ActionSuccessResponseDTO;
import com.example.FoodOrderApplication.dto.response.DataPageResponseDTO;
import com.example.FoodOrderApplication.dto.response.cart.CartResponseDTO;
import com.example.FoodOrderApplication.dto.response.cart.CheckoutResponseDTO;
import com.example.FoodOrderApplication.dto.response.category.CategoryResponseDTO;
import com.example.FoodOrderApplication.dto.response.menu.MenuResponseDTO;
import com.example.FoodOrderApplication.dto.response.order.OrderDetailResponseDTO;
import com.example.FoodOrderApplication.entity.Cart;
import com.example.FoodOrderApplication.entity.Category;
import com.example.FoodOrderApplication.entity.Menu;
import com.example.FoodOrderApplication.entity.Order;
import com.example.FoodOrderApplication.service.CartService;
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
@RequestMapping("/carts")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping
    public ResponseEntity<DataPageResponseDTO> getMyCarts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit
    ){
        Page<Cart> cartPage = cartService.getMyCarts(page, limit);

        List<CartResponseDTO> cartResponseDTO = cartPage.stream()
                .map(cart -> {
                    MenuResponseDTO menuDTO = null;
                    if(cart.getMenu() != null){
                        Menu menu = cart.getMenu();
                        menuDTO = new MenuResponseDTO(
                                menu.getId(),
                                menu.getCategory().getId(),
                                menu.getName(),
                                menu.getPrice(),
                                menu.getStock(),
                                menu.getDescription()
                        );
                    }

                    return new CartResponseDTO(
                            cart.getId(),
                            menuDTO,
                            cart.getQuantity()
                    );
                })
                .toList();

        Map<String, Object> pagination = new HashMap<>();
        pagination.put("current_page", cartPage.getNumber() + 1);
        pagination.put("total_pages", cartPage.getTotalPages());
        pagination.put("total_items", cartPage.getTotalElements());

        DataPageResponseDTO response = new DataPageResponseDTO(
                HttpStatus.OK.value(),
                cartResponseDTO,
                pagination
        );

        return  ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping
    public ResponseEntity<ActionSuccessResponseDTO> addCart(@Valid @RequestBody AddCartRequestDTO request){
        Cart cart = cartService.addCart(request);

        MenuResponseDTO menuDTO = null;
        if (cart.getMenu() != null) {
            Menu menu = cart.getMenu();
            menuDTO = new MenuResponseDTO(
                    menu.getId(),
                    menu.getCategory().getId(),
                    menu.getName(),
                    menu.getPrice(),
                    menu.getStock(),
                    menu.getDescription()
            );
        }

        CartResponseDTO addCartResponseDTO = new CartResponseDTO(
                cart.getId(),
                menuDTO,
                cart.getQuantity()
        );

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.CREATED.value(),
                "Cart berhasil ditambahkan",
                addCartResponseDTO
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActionSuccessResponseDTO> updateCart(@PathVariable("id") Long id, @Valid @RequestBody UpdateCartRequestDTO request){
        Cart cart = cartService.updateCart(id, request);

        MenuResponseDTO menuDTO = null;
        if (cart.getMenu() != null) {
            Menu menu = cart.getMenu();
            menuDTO = new MenuResponseDTO(
                    menu.getId(),
                    menu.getCategory().getId(),
                    menu.getName(),
                    menu.getPrice(),
                    menu.getStock(),
                    menu.getDescription()
            );
        }

        CartResponseDTO addCartResponseDTO = new CartResponseDTO(
                cart.getId(),
                menuDTO,
                cart.getQuantity()
        );

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.OK.value(),
                "Cart berhasil diupdate",
                addCartResponseDTO
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ActionSuccessResponseDTO> deleteCart(@PathVariable("id") Long id){
        Cart cart = cartService.deleteCart(id);

        MenuResponseDTO menuDTO = null;
        if (cart.getMenu() != null) {
            Menu menu = cart.getMenu();
            menuDTO = new MenuResponseDTO(
                    menu.getId(),
                    menu.getCategory().getId(),
                    menu.getName(),
                    menu.getPrice(),
                    menu.getStock(),
                    menu.getDescription()
            );
        }

        CartResponseDTO addCartResponseDTO = new CartResponseDTO(
                cart.getId(),
                menuDTO,
                cart.getQuantity()
        );

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.OK.value(),
                "Cart berhasil dihapus",
                addCartResponseDTO
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/checkout")
    public ResponseEntity<ActionSuccessResponseDTO> checkout(@RequestBody CheckoutRequestDTO request){
        Order order = cartService.checkout(request);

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

        CheckoutResponseDTO checkoutResponseDTO = new CheckoutResponseDTO(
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
                HttpStatus.CREATED.value(),
                "Checkout berhasil",
                checkoutResponseDTO
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
