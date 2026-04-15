package com.abhishek.hospitalManagement.appointment;

import com.abhishek.hospitalManagement.appointment.dto.AppointmentRequest;
import com.abhishek.hospitalManagement.appointment.dto.AppointmentResponse;
import com.abhishek.hospitalManagement.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    // Front Desk books appointment
    @PostMapping
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'ADMIN')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> book(
            @Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Appointment booked",
                        appointmentService.bookAppointment(request)));
    }

    // Doctor sees today's appointments
    @GetMapping("/today/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getToday(
            @PathVariable Long doctorId) {
        return ResponseEntity.ok(
                ApiResponse.success("Today's appointments",
                        appointmentService.getTodayAppointments(doctorId)));
    }

    // Get by date — Front Desk / Admin
    @GetMapping("/date/{date}")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getByDate(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(
                ApiResponse.success("Appointments for date",
                        appointmentService.getByDate(date)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Appointment fetched",
                        appointmentService.getById(id)));
    }

    // Update status
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DOCTOR', 'FRONT_DESK', 'ADMIN')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam AppointmentStatus status) {
        return ResponseEntity.ok(
                ApiResponse.success("Status updated",
                        appointmentService.updateStatus(id, status)));
    }
}