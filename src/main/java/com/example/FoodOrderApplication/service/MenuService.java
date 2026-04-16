package com.example.FoodOrderApplication.service;

import com.example.FoodOrderApplication.config.SecurityUtil;
import com.example.FoodOrderApplication.dto.request.menu.AddMenuRequestDTO;
import com.example.FoodOrderApplication.dto.request.menu.UpdateMenuRequestDTO;
import com.example.FoodOrderApplication.entity.Category;
import com.example.FoodOrderApplication.entity.Menu;
import com.example.FoodOrderApplication.exception.custom.BusinessException;
import com.example.FoodOrderApplication.exception.custom.DataNotFoundException;
import com.example.FoodOrderApplication.repository.CategoryRepository;
import com.example.FoodOrderApplication.repository.MenuRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MenuService {
    private final MenuRepository menuRepository;
    private final CategoryRepository categoryRepository;

    public Page<Menu> getAllMenus(int page, int limit){
        if(page < 1) page = 1;
        if(limit > 100) limit = 100;

        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());

        return menuRepository.findByIsDeleted(false, pageable);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Menu addMenu(AddMenuRequestDTO request){
        Category category = categoryRepository.findByIdAndIsDeleted(request.getCategoryId(), false)
                .orElseThrow(() -> new DataNotFoundException("category_id " + request.getCategoryId() + " tidak tersedia"));

        Optional<Menu> checkMenuName = menuRepository.findByNameAndIsDeleted(request.getName(), false);

        if(checkMenuName.isPresent()){
            throw new BusinessException("Nama menu sudah ada");
        }

        Menu menu = new Menu();
        menu.setCategory(category);
        menu.setName(request.getName());
        menu.setPrice(request.getPrice());
        menu.setStock(request.getStock());
        menu.setDescription(request.getDescription());
        return menuRepository.save(menu);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Menu updateMenu(Long id, UpdateMenuRequestDTO request){
        Menu menu = menuRepository.findByIdAndIsDeleted(id, false)
                .orElseThrow(() -> new DataNotFoundException("menu_id " + id + " tidak ditemukan"));

        if (request.getCategoryId() != null) {
            Category category = categoryRepository
                    .findByIdAndIsDeleted(request.getCategoryId(), false)
                    .orElseThrow(() -> new DataNotFoundException(
                            "category_id " + request.getCategoryId() + " tidak tersedia"));
            menu.setCategory(category);
        }

        Optional<Menu> checkMenuName = menuRepository.findByNameAndIsDeleted(request.getName(), false);

        if(checkMenuName.isPresent() && !checkMenuName.get().getId().equals(id)){
            throw new BusinessException("Nama menu sudah ada");
        }

        if(request.getName() != null && !request.getName().isBlank()){
            menu.setName(request.getName());
        }

        if(request.getPrice() != null && request.getPrice().compareTo(BigDecimal.ZERO) > 0){
            menu.setPrice(request.getPrice());
        }

        if(request.getStock() != null){
            menu.setStock(request.getStock());
        }

        if(request.getDescription() != null && !request.getDescription().isBlank()){
            menu.setDescription(request.getDescription());
        }

        return menuRepository.save(menu);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Menu deleteMenu(Long id){
        Menu menu = menuRepository.findByIdAndIsDeleted(id, false)
                .orElseThrow(() -> new DataNotFoundException("menu_id " + id + " tidak ditemukan"));

        menu.setIsDeleted(true);
        menu.setDeletedAt(LocalDateTime.now());
        menu.setDeletedBy(SecurityUtil.getCurrentUsername());
        return menuRepository.save(menu);
    }
}
