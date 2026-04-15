package com.abhishek.hospitalManagement.patient.dto;

import com.abhishek.hospitalManagement.patient.Gender;
import com.abhishek.hospitalManagement.patient.PatientType;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

// What we send back after registering or fetching a patient
@Data
public class PatientResponse {
    private Long id;
    private String regNumber;      // auto-generated — not in request
    private String fullName;
    private LocalDate dob;
    private Gender gender;
    private String bloodGroup;
    private String phone;
    private String email;
    private String address;
    private String emergencyContact;
    private PatientType patientType;
    private String registeredBy;   // just the name — not the full User object
    private LocalDateTime createdAt;
}