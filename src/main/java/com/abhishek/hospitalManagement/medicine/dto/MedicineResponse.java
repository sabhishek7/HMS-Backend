package com.abhishek.hospitalManagement.medicine.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MedicineResponse {
    private Long id;
    private String name;
    private String genericName;
    private String category;
    private String unit;
    private BigDecimal price;
    private Integer stock;
    private boolean active;
    private LocalDateTime createdAt;
}