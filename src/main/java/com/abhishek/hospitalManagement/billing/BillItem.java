package com.abhishek.hospitalManagement.billing;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "bill_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "bill_id", nullable = false)
    private Bill bill;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type")
    private BillItemType itemType; // CONSULTATION, MEDICINE, LAB_TEST

    @Column(name = "item_name", length = 100)
    private String itemName;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    private Integer quantity;

    @Column(precision = 10, scale = 2)
    private BigDecimal subtotal;
}