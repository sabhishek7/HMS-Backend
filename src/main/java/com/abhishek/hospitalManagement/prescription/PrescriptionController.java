package com.abhishek.hospitalManagement.prescription;

import com.abhishek.hospitalManagement.common.ApiResponse;
import com.abhishek.hospitalManagement.prescription.dto.PrescriptionRequest;
import com.abhishek.hospitalManagement.prescription.dto.PrescriptionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    // Doctor writes prescription
    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> save(
            @Valid @RequestBody PrescriptionRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Prescription saved",
                        prescriptionService.savePrescription(request)));
    }

    // Get prescription by appointment
    @GetMapping("/{appointmentId}")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> get(
            @PathVariable Long appointmentId) {
        return ResponseEntity.ok(
                ApiResponse.success("Prescription fetched",
                        prescriptionService.getPrescription(appointmentId)));
    }
}