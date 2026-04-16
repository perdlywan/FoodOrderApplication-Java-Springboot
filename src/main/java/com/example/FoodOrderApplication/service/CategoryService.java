package com.example.FoodOrderApplication.service;

import com.example.FoodOrderApplication.config.SecurityUtil;
import com.example.FoodOrderApplication.dto.request.category.AddCategoryRequestDTO;
import com.example.FoodOrderApplication.entity.Category;
import com.example.FoodOrderApplication.exception.custom.BusinessException;
import com.example.FoodOrderApplication.exception.custom.DataNotFoundException;
import com.example.FoodOrderApplication.repository.CategoryRepository;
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

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public Page<Category> getAllCategories(int page, int limit){
        if(page < 1) page = 1;
        if(limit > 100) limit = 100;

        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());

        return categoryRepository.findByIsDeleted(false, pageable);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Category addCategory(AddCategoryRequestDTO request){
        Optional<Category> checkCategoryName = categoryRepository.findByNameAndIsDeleted(request.getName(), false);

        if(checkCategoryName.isPresent()){
            throw new BusinessException("Kategori sudah ada");
        }

        Category category = new Category();
        category.setName(request.getName());

        return categoryRepository.save(category);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Category updateCategory(Long id, AddCategoryRequestDTO request){
        Category category = categoryRepository.findByIdAndIsDeleted(id, false)
                .orElseThrow(() -> new DataNotFoundException("Kategori tidak ditemukan"));

        Optional<Category> checkCategoryName = categoryRepository.findByNameAndIsDeleted(request.getName(), false);

        if(checkCategoryName.isPresent()){
            throw new BusinessException("Kategori sudah ada");
        }

        category.setName(request.getName());
        return categoryRepository.save(category);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Category deleteCategory(Long id){
        Category category = categoryRepository.findByIdAndIsDeleted(id, false)
                .orElseThrow(() -> new DataNotFoundException("Kategori tidak ditemukan"));

        category.setIsDeleted(true);
        category.setDeletedAt(LocalDateTime.now());
        category.setDeletedBy(SecurityUtil.getCurrentUsername());
        return categoryRepository.save(category);
    }
}
