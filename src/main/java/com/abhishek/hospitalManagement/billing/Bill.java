package com.abhishek.hospitalManagement.billing;

import com.abhishek.hospitalManagement.appointment.Appointment;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "bills")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "appointment_id",
                nullable = false, unique = true)
    private Appointment appointment;

    @Column(name = "consultation_fee",
            precision = 10, scale = 2)
    private BigDecimal consultationFee = BigDecimal.ZERO;

    @Column(name = "medicine_total",
            precision = 10, scale = 2)
    private BigDecimal medicineTotal = BigDecimal.ZERO;

    @Column(name = "lab_test_total",
            precision = 10, scale = 2)
    private BigDecimal labTestTotal = BigDecimal.ZERO;

    @Column(name = "total_amount",
            nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @OneToMany(mappedBy = "bill",
               cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BillItem> items;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}