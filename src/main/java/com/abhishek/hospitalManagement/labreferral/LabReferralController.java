package com.abhishek.hospitalManagement.labreferral;

import com.abhishek.hospitalManagement.common.ApiResponse;
import com.abhishek.hospitalManagement.labreferral.dto.LabReferralRequest;
import com.abhishek.hospitalManagement.labreferral.dto.LabReferralResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/lab-referrals")
@RequiredArgsConstructor
public class LabReferralController {

    private final LabReferralService labReferralService;

    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<LabReferralResponse>> save(
            @Valid @RequestBody LabReferralRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Lab referrals saved",
                        labReferralService.saveReferrals(request)));
    }

    @GetMapping("/{appointmentId}")
    public ResponseEntity<ApiResponse<LabReferralResponse>> get(
            @PathVariable Long appointmentId) {
        return ResponseEntity.ok(
                ApiResponse.success("Lab referrals fetched",
                        labReferralService.getReferrals(appointmentId)));
    }
}