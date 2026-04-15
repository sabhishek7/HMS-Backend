package com.abhishek.hospitalManagement.patient.dto;


import com.abhishek.hospitalManagement.patient.Gender;
import com.abhishek.hospitalManagement.patient.PatientType;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

// What frontend sends when registering a patient
@Data
public class PatientRequest {

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Name must be 2-100 characters")
    private String fullName;

    private LocalDate dob;  // optional

    @NotNull(message = "Gender is required")
    private Gender gender;

    private String bloodGroup;  // optional

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter valid 10-digit phone")
    private String phone;

    @Email(message = "Enter valid email")
    private String email;  // optional

    private String address;  // optional

    private String emergencyContact;  // optional

    @NotNull(message = "Patient type is required")
    private PatientType patientType;
}