package com.abhishek.hospitalManagement.labreferral.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class LabReferralResponse {
    private Long appointmentId;
    private String patientName;
    private List<LabReferralItemResponse> labTests;

    @Data
    public static class LabReferralItemResponse {
        private Long id;
        private Long labTestId;
        private String labTestName;
        private String category;
        private BigDecimal price;
        private String remarks;
        private LocalDateTime createdAt;
    }
}