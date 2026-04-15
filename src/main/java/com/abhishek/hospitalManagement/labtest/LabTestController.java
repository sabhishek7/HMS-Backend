package com.abhishek.hospitalManagement.labtest;

import com.abhishek.hospitalManagement.common.ApiResponse;
import com.abhishek.hospitalManagement.labtest.dto.LabTestRequest;
import com.abhishek.hospitalManagement.labtest.dto.LabTestResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/lab-tests")
@RequiredArgsConstructor
public class LabTestController {

    private final LabTestService labTestService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LabTestResponse>> add(
            @Valid @RequestBody LabTestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Lab test added",
                        labTestService.addLabTest(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LabTestResponse>>> getAll() {
        return ResponseEntity.ok(
                ApiResponse.success("Lab tests fetched",
                        labTestService.getAllLabTests()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LabTestResponse>> getById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Lab test fetched",
                        labTestService.getLabTestById(id)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<LabTestResponse>>> search(
            @RequestParam String keyword) {
        return ResponseEntity.ok(
                ApiResponse.success("Search results",
                        labTestService.searchLabTests(keyword)));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<LabTestResponse>>> getByCategory(
            @PathVariable String category) {
        return ResponseEntity.ok(
                ApiResponse.success("Lab tests by category",
                        labTestService.getByCategory(category)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LabTestResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody LabTestRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Lab test updated",
                        labTestService.updateLabTest(id, request)));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LabTestResponse>> deactivate(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Lab test deactivated",
                        labTestService.deactivateLabTest(id)));
    }
}