package com.abhishek.hospitalManagement.prescription.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class PrescriptionRequest {

    @NotNull(message = "Appointment ID is required")
    private Long appointmentId;

    @NotNull(message = "Medicines are required")
    private List<PrescriptionItemRequest> medicines;

    @Data
    public static class PrescriptionItemRequest {
        @NotNull
        private Long medicineId;

        @NotNull
        @Min(1)
        private Integer quantity;

        private String dosage;
        private String instructions;
    }
}