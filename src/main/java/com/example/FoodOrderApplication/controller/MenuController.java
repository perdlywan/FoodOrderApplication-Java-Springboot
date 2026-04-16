package com.example.FoodOrderApplication.controller;

import com.example.FoodOrderApplication.dto.request.menu.AddMenuRequestDTO;
import com.example.FoodOrderApplication.dto.request.menu.UpdateMenuRequestDTO;
import com.example.FoodOrderApplication.dto.response.ActionSuccessResponseDTO;
import com.example.FoodOrderApplication.dto.response.DataPageResponseDTO;
import com.example.FoodOrderApplication.dto.response.category.CategoryResponseDTO;
import com.example.FoodOrderApplication.dto.response.menu.MenuResponseDTO;
import com.example.FoodOrderApplication.entity.Category;
import com.example.FoodOrderApplication.entity.Menu;
import com.example.FoodOrderApplication.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/menus")
@RequiredArgsConstructor
public class MenuController {
    private final MenuService menuService;

    @GetMapping
    public ResponseEntity<DataPageResponseDTO> getAllMenus(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit
    ){
        Page<Menu> menuPage = menuService.getAllMenus(page, limit);

        List<MenuResponseDTO> menus = menuPage.getContent()
                .stream()
                .map(menu -> new MenuResponseDTO(
                        menu.getId(),
                        menu.getCategory().getId(),
                        menu.getName(),
                        menu.getPrice(),
                        menu.getStock(),
                        menu.getDescription()
                ))
                .toList();

        Map<String, Object> pagination = new HashMap<>();
        pagination.put("current_page", menuPage.getNumber() + 1);
        pagination.put("total_pages", menuPage.getTotalPages());
        pagination.put("total_items", menuPage.getTotalElements());

        DataPageResponseDTO response = new DataPageResponseDTO(
                HttpStatus.OK.value(),
                menus,
                pagination
        );

        return  ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping
    public ResponseEntity<ActionSuccessResponseDTO> addMenu(@Valid @RequestBody AddMenuRequestDTO request){
        Menu menu =  menuService.addMenu(request);

        MenuResponseDTO menuResponseDTO = new MenuResponseDTO(
                menu.getId(),
                menu.getCategory().getId(),
                menu.getName(),
                menu.getPrice(),
                menu.getStock(),
                menu.getDescription()
        );

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.CREATED.value(),
                "Menu berhasil ditambahkan",
                menuResponseDTO
        );

        return  ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActionSuccessResponseDTO> updateMenu(@PathVariable("id") Long id, @Valid @RequestBody UpdateMenuRequestDTO request){
        Menu menu =  menuService.updateMenu(id, request);

        MenuResponseDTO menuResponseDTO = new MenuResponseDTO(
                menu.getId(),
                menu.getCategory().getId(),
                menu.getName(),
                menu.getPrice(),
                menu.getStock(),
                menu.getDescription()
        );

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.OK.value(),
                "Produk berhasil diupdate",
                menuResponseDTO
        );

        return  ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ActionSuccessResponseDTO> deleteMenu(@PathVariable("id") Long id){
        Menu menu =  menuService.deleteMenu(id);

        MenuResponseDTO menuResponseDTO = new MenuResponseDTO(
                menu.getId(),
                menu.getCategory().getId(),
                menu.getName(),
                menu.getPrice(),
                menu.getStock(),
                menu.getDescription()
        );

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.OK.value(),
                "Menu berhasil dihapus",
                menuResponseDTO
        );

        return  ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
