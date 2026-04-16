package com.example.FoodOrderApplication.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class DataPageResponseDTO {
    private int status;
    private Object data;
    private Object pagination;
}

