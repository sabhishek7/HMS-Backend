package com.abhishek.hospitalManagement.patient;
import com.abhishek.hospitalManagement.user.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "patients")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder                    // enables Patient.builder().fullName("x").build()
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reg_number", unique = true, nullable = false, length = 20)
    private String regNumber;   // auto-generated: HMS-2026-00001

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    private LocalDate dob;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Column(name = "blood_group", length = 5)
    private String bloodGroup;

    @Column(nullable = false, length = 15)
    private String phone;

    private String email;

    @Column(columnDefinition = "TEXT")  // TEXT type instead of VARCHAR
    private String address;

    @Column(name = "emergency_contact", length = 15)
    private String emergencyContact;

    @Enumerated(EnumType.STRING)
    @Column(name = "patient_type", nullable = false)
    private PatientType patientType;

    // Many patients can be registered by one user
    // LAZY = don't load User from DB unless we explicitly access it
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registered_by") // FK column name in patients table
    private User registeredBy;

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