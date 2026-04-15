package com.abhishek.hospitalManagement.patient;

import com.abhishek.hospitalManagement.patient.dto.PatientRequest;
import com.abhishek.hospitalManagement.patient.dto.PatientResponse;
import com.abhishek.hospitalManagement.user.User;
import com.abhishek.hospitalManagement.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    // @Transactional — one DB write operation
    @Transactional
    public PatientResponse registerPatient(PatientRequest request) {

        // Builder pattern — clean way to create objects
        Patient patient = Patient.builder()
                .regNumber(generateRegNumber())   // auto-generate
                .fullName(request.getFullName())
                .dob(request.getDob())
                .gender(request.getGender())
                .bloodGroup(request.getBloodGroup())
                .phone(request.getPhone())
                .email(request.getEmail())
                .address(request.getAddress())
                .emergencyContact(request.getEmergencyContact())
                .patientType(request.getPatientType())
                .registeredBy(getCurrentUser())   // from JWT token
                .build();

        // save() → INSERT into patients table
        Patient saved = patientRepository.save(patient);

        // Never return entity — convert to DTO
        return toResponse(saved);
    }

    // No @Transactional needed — read only operation
    public Page<PatientResponse> getAllPatients(int page, int size, String type) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").descending());

        if (type != null) {
            // filter by OPD or IPD
            PatientType patientType = PatientType.valueOf(type.toUpperCase());
            return patientRepository
                    .findByPatientType(patientType, pageable)
                    .map(this::toResponse);  // convert each Patient → PatientResponse
        }

        return patientRepository.findAll(pageable).map(this::toResponse);
    }

    public PatientResponse getPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                    "Patient not found with id: " + id));
        return toResponse(patient);
    }

    public Page<PatientResponse> searchPatients(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return patientRepository.searchPatients(query, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public PatientResponse updatePatient(Long id, PatientRequest request) {
        // First find — throw 404 if not found
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                    "Patient not found with id: " + id));

        // Update fields
        patient.setFullName(request.getFullName());
        patient.setDob(request.getDob());
        patient.setGender(request.getGender());
        patient.setBloodGroup(request.getBloodGroup());
        patient.setPhone(request.getPhone());
        patient.setEmail(request.getEmail());
        patient.setAddress(request.getAddress());
        patient.setEmergencyContact(request.getEmergencyContact());
        patient.setPatientType(request.getPatientType());

        // save() on existing entity → UPDATE (not INSERT)
        return toResponse(patientRepository.save(patient));
    }

    // ── Private Helpers ──────────────────────────────────────────────────

    // Generates: HMS-2026-00001, HMS-2026-00002 etc
    private String generateRegNumber() {
        String year = String.valueOf(LocalDate.now().getYear());
        long count = patientRepository.count() + 1;
        return String.format("HMS-%s-%05d", year, count);
        // %05d = pad with zeros to 5 digits: 1 → 00001
    }

    // Gets the currently logged-in user from JWT token
    private User getCurrentUser() {
        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();  // extracts username from token
        return userRepository.findByUsername(username).orElse(null);
    }

//    public List<PatientResponse> getPatientsByType(PatientType type) {
//        return patientRepository.findByPatientType(type)
//                .stream()
//                .map(this::toResponse)
//                .collect(Collectors.toList());
//    }

    public Page<PatientResponse> getPatientsByType(PatientType type, int page, int size) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").descending());
        return patientRepository.findByPatientType(type, pageable)
                .map(this::toResponse);
    }


    // Converts Patient entity → PatientResponse DTO
    // Private because only this service uses it
    private PatientResponse toResponse(Patient patient) {
        PatientResponse res = new PatientResponse();
        res.setId(patient.getId());
        res.setRegNumber(patient.getRegNumber());
        res.setFullName(patient.getFullName());
        res.setDob(patient.getDob());
        res.setGender(patient.getGender());
        res.setBloodGroup(patient.getBloodGroup());
        res.setPhone(patient.getPhone());
        res.setEmail(patient.getEmail());
        res.setAddress(patient.getAddress());
        res.setEmergencyContact(patient.getEmergencyContact());
        res.setPatientType(patient.getPatientType());
        res.setCreatedAt(patient.getCreatedAt());

        // Only take the name — not the full User object
        // Avoids lazy loading issue
        if (patient.getRegisteredBy() != null) {
            res.setRegisteredBy(patient.getRegisteredBy().getFullName());
        }
        return res;
    }
}