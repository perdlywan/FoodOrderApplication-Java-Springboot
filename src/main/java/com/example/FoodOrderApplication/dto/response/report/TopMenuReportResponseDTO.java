package com.example.FoodOrderApplication.dto.response.report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class TopMenuReportResponseDTO {
    private String nama;
    private Integer totalTerjual;
}
