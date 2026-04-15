package com.abhishek.hospitalManagement.labreferral.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class LabReferralRequest {

    @NotNull(message = "Appointment ID is required")
    private Long appointmentId;

    @NotNull(message = "Lab tests are required")
    private List<LabReferralItemRequest> labTests;

    @Data
    public static class LabReferralItemRequest {
        @NotNull
        private Long labTestId;
        private String remarks;
    }
}