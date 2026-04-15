package com.abhishek.hospitalManagement.prescription.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PrescriptionResponse {
    private Long appointmentId;
    private String patientName;
    private String doctorName;
    private List<PrescriptionItemResponse> medicines;

    @Data
    public static class PrescriptionItemResponse {
        private Long id;
        private Long medicineId;
        private String medicineName;
        private String unit;
        private BigDecimal price;
        private Integer quantity;
        private String dosage;
        private String instructions;
        private LocalDateTime createdAt;
    }
}