package com.abhishek.hospitalManagement.billing.dto;

import com.abhishek.hospitalManagement.billing.BillItemType;
import com.abhishek.hospitalManagement.billing.PaymentStatus;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BillResponse {
    private Long id;
    private Long appointmentId;
    private String patientName;
    private String doctorName;
    private BigDecimal consultationFee;
    private BigDecimal medicineTotal;
    private BigDecimal labTestTotal;
    private BigDecimal totalAmount;
    private PaymentStatus paymentStatus;
    private List<BillItemResponse> items;
    private LocalDateTime createdAt;

    @Data
    public static class BillItemResponse {
        private Long id;
        private BillItemType itemType;
        private String itemName;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
    }
}