package com.abhishek.hospitalManagement.user.dto;

import com.abhishek.hospitalManagement.user.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserCreateRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private String email;

    @NotNull(message = "Role is required")
    private Role role;  // DOCTOR, NURSE, FRONT_DESK, ADMIN

    // ── Doctor specific fields ──────────────────────
    private String specialization;
    private String qualification;
    private Integer experienceYears;
    private BigDecimal consultationFee;

    // ── Nurse specific fields ───────────────────────
    private String department;
    private BigDecimal serviceFee;
}