package com.abhishek.hospitalManagement.patient;


import com.abhishek.hospitalManagement.common.ApiResponse;
import com.abhishek.hospitalManagement.patient.dto.PatientRequest;
import com.abhishek.hospitalManagement.patient.dto.PatientResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/patients")   // base URL for all methods below
@RequiredArgsConstructor              // constructor injection
public class PatientController {

    private final PatientService patientService;  // injected by Spring

    // POST /api/v1/patients/register
    // @Valid triggers PatientRequest validations (@NotBlank, @Pattern etc)
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<PatientResponse>> register(
            @Valid @RequestBody PatientRequest request) {

        PatientResponse response = patientService.registerPatient(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)   // 201
                .body(ApiResponse.success("Patient registered successfully", response));
    }

    // GET /api/v1/patients?page=0&size=10&type=OPD
    // defaultValue means: if param not sent, use this value
    @GetMapping
    public ResponseEntity<ApiResponse<Page<PatientResponse>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type) {  // type is optional

        return ResponseEntity.ok(
            ApiResponse.success("Patients fetched",
                patientService.getAllPatients(page, size, type))
        );
    }

    // GET /api/v1/patients/5
    // {id} in URL → @PathVariable Long id in method
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PatientResponse>> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            ApiResponse.success("Patient fetched",
                patientService.getPatientById(id))
        );
    }

    // GET /api/v1/patients/search?query=ravi
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<PatientResponse>>> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
            ApiResponse.success("Search results",
                patientService.searchPatients(query, page, size))
        );
    }

    // PUT /api/v1/patients/5
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PatientResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody PatientRequest request) {

        return ResponseEntity.ok(
            ApiResponse.success("Patient updated",
                patientService.updatePatient(id, request))
        );
    }
    @GetMapping("/type/{type}")
    public ResponseEntity<ApiResponse<Page<PatientResponse>>> getByType(
            @PathVariable String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PatientType patientType = PatientType.valueOf(type.toUpperCase());
        Page<PatientResponse> patients =
                patientService.getPatientsByType(patientType, page, size);
        return ResponseEntity.ok(
                ApiResponse.success("Patients fetched by type", patients));
    }
}