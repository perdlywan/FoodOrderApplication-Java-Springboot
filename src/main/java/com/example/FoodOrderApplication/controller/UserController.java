package com.example.FoodOrderApplication.controller;

import com.example.FoodOrderApplication.dto.request.user.AddUserRequestDTO;
import com.example.FoodOrderApplication.dto.response.ActionSuccessResponseDTO;
import com.example.FoodOrderApplication.dto.response.user.AddUserResponseDTO;
import com.example.FoodOrderApplication.entity.User;
import com.example.FoodOrderApplication.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<ActionSuccessResponseDTO> addUser(@Valid @RequestBody AddUserRequestDTO request) {
        User user = userService.addUser(request);

        AddUserResponseDTO addUserResponseDTO = new AddUserResponseDTO(
                user.getId(),
                user.getUsername()
        );

        ActionSuccessResponseDTO response = new ActionSuccessResponseDTO(
                HttpStatus.CREATED.value(),
                "User berhasil ditambahkan",
                addUserResponseDTO
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
