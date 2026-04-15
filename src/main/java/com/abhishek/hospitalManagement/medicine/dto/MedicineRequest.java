package com.abhishek.hospitalManagement.medicine.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class MedicineRequest {

    @NotBlank(message = "Medicine name is required")
    private String name;

    private String genericName;

    private String category;

    private String unit;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false,
                message = "Price must be greater than 0")
    private BigDecimal price;

    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock = 0;
}