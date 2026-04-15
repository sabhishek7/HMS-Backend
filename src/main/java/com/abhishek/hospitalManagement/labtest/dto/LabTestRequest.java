package com.abhishek.hospitalManagement.labtest.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class LabTestRequest {

    @NotBlank(message = "Lab test name is required")
    private String name;

    private String description;

    private String category;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false,
                message = "Price must be greater than 0")
    private BigDecimal price;
}