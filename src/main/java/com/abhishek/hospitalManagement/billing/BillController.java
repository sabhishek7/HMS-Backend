package com.abhishek.hospitalManagement.billing;

import com.abhishek.hospitalManagement.billing.dto.BillResponse;
import com.abhishek.hospitalManagement.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bills")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    // Front Desk generates bill
    @PostMapping("/generate/{appointmentId}")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'ADMIN')")
    public ResponseEntity<ApiResponse<BillResponse>> generate(
            @PathVariable Long appointmentId) {
        return ResponseEntity.ok(
                ApiResponse.success("Bill generated",
                        billService.generateBill(appointmentId)));
    }

    // Get bill by appointment
    @GetMapping("/{appointmentId}")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'ADMIN')")
    public ResponseEntity<ApiResponse<BillResponse>> get(
            @PathVariable Long appointmentId) {
        return ResponseEntity.ok(
                ApiResponse.success("Bill fetched",
                        billService.getBill(appointmentId)));
    }

    // Mark as paid
    @PutMapping("/{appointmentId}/pay")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'ADMIN')")
    public ResponseEntity<ApiResponse<BillResponse>> markPaid(
            @PathVariable Long appointmentId) {
        return ResponseEntity.ok(
                ApiResponse.success("Payment recorded",
                        billService.markAsPaid(appointmentId)));
    }
}