package com.abhishek.hospitalManagement.labtest.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class LabTestResponse {
    private Long id;
    private String name;
    private String description;
    private String category;
    private BigDecimal price;
    private boolean active;
    private LocalDateTime createdAt;
}