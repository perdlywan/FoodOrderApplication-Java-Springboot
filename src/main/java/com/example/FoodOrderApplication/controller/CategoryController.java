package com.example.FoodOrderApplication.controller;

import com.example.FoodOrderApplication.dto.request.category.AddCategoryRequestDTO;
import com.example.FoodOrderApplication.dto.response.ActionSuccessResponseDTO;
import com.example.FoodOrderApplication.dto.response.DataPageResponseDTO;
import com.example.FoodOrderApplication.dto.response.category.CategoryResponseDTO;
import com.example.FoodOrderApplication.entity.Category;
import com.example.FoodOrderApplication.service.CategoryService;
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
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<DataPageResponseDTO> getAllCategories(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit
    ){
        Page<Category> categoryPage = categoryService.getAllCategories(page, limit);

        List<CategoryResponseDTO> categories = categoryPage.getContent()
                .stream()
                .map(category -> new CategoryResponseDTO(
                        category.getId(),
                        category.getName()
                ))
                .toList();

        Map<String, Object> pagination = new HashMap<>();
        pagination.put("current_page", categoryPage.getNumber() + 1);
        pagination.put("total_pages", categoryPage.getTotalPages());
        pagination.put("total_items", categoryPage.getTotalElements());

        DataPageResponseDTO response = new DataPageResponseDTO(
                HttpStatus.OK.value(),
                categories,
                pagination
        );

        return  ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping
    public ResponseEntity<ActionSuccessResponseDTO> addCategory(@Valid @RequestBody AddCategoryRequestDTO request){
        Category category = categoryService.addCategory(request);

        CategoryResponseDTO addCategoryResponseDTO = new CategoryResponseDTO(
                category.getId(),
                category.getName()
        );

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.CREATED.value(),
                "Category berhasil ditambahkan",
                addCategoryResponseDTO
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActionSuccessResponseDTO> updateCategoryName(@PathVariable("id") Long id, @Valid @RequestBody AddCategoryRequestDTO request){
        Category category =  categoryService.updateCategory(id, request);

        CategoryResponseDTO categoryResponseDTO = new CategoryResponseDTO(category.getId(), category.getName());

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.OK.value(),
                "Kategori berhasil diupdate",
                categoryResponseDTO
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ActionSuccessResponseDTO> deleteCategory(@PathVariable("id") Long id){
        Category category = categoryService.deleteCategory(id);

        CategoryResponseDTO categoryResponseDTO = new CategoryResponseDTO(category.getId(), category.getName());

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.OK.value(),
                "Kategori berhasil dihapus",
                categoryResponseDTO
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
