package com.abhishek.hospitalManagement.medicine;

import com.abhishek.hospitalManagement.common.ApiResponse;
import com.abhishek.hospitalManagement.medicine.dto.MedicineRequest;
import com.abhishek.hospitalManagement.medicine.dto.MedicineResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineService medicineService;

    // Only ADMIN adds medicines
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MedicineResponse>> add(
            @Valid @RequestBody MedicineRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Medicine added",
                        medicineService.addMedicine(request)));
    }

    // All roles can view medicines (doctor needs this for prescription)
    @GetMapping
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> getAll() {
        return ResponseEntity.ok(
                ApiResponse.success("Medicines fetched",
                        medicineService.getAllMedicines()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicineResponse>> getById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Medicine fetched",
                        medicineService.getMedicineById(id)));
    }

    // Search medicines — doctor uses this while writing prescription
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> search(
            @RequestParam String keyword) {
        return ResponseEntity.ok(
                ApiResponse.success("Search results",
                        medicineService.searchMedicines(keyword)));
    }

    // Only ADMIN updates price
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MedicineResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody MedicineRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Medicine updated",
                        medicineService.updateMedicine(id, request)));
    }

    // Only ADMIN deactivates
    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MedicineResponse>> deactivate(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Medicine deactivated",
                        medicineService.deactivateMedicine(id)));
    }
}