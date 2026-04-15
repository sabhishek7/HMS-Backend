package com.abhishek.hospitalManagement.appointment;

import com.abhishek.hospitalManagement.appointment.dto.AppointmentRequest;
import com.abhishek.hospitalManagement.appointment.dto.AppointmentResponse;
import com.abhishek.hospitalManagement.doctor.DoctorProfileRepository;
import com.abhishek.hospitalManagement.patient.Patient;
import com.abhishek.hospitalManagement.patient.PatientRepository;
import com.abhishek.hospitalManagement.user.Role;
import com.abhishek.hospitalManagement.user.User;
import com.abhishek.hospitalManagement.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;

    @Transactional
    public AppointmentResponse bookAppointment(AppointmentRequest request) {

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Patient not found"));

        User doctor = userRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Doctor not found"));

        if (doctor.getRole() != Role.DOCTOR) {
            throw new RuntimeException("Selected user is not a doctor");
        }

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(request.getAppointmentDate())
                .appointmentTime(request.getAppointmentTime())
                .notes(request.getNotes())
                .status(AppointmentStatus.BOOKED)
                .build();

        return toResponse(appointmentRepository.save(appointment));
    }

    // Doctor calls this — today's appointments
    public List<AppointmentResponse> getTodayAppointments(Long doctorId) {
        return appointmentRepository
                .findByDoctorIdAndAppointmentDate(doctorId, LocalDate.now())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // All appointments for a date (Admin / Front Desk view)
    public List<AppointmentResponse> getByDate(LocalDate date) {
        return appointmentRepository.findByAppointmentDate(date)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public AppointmentResponse getById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public AppointmentResponse updateStatus(
            Long id, AppointmentStatus status) {
        Appointment appointment = findById(id);
        appointment.setStatus(status);
        return toResponse(appointmentRepository.save(appointment));
    }

    // ── Private Helpers ───────────────────────────────

    private Appointment findById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Appointment not found with id: " + id));
    }

    private AppointmentResponse toResponse(Appointment a) {
        AppointmentResponse res = new AppointmentResponse();
        res.setId(a.getId());
        res.setPatientId(a.getPatient().getId());
        res.setPatientName(a.getPatient().getFullName());
        res.setPatientPhone(a.getPatient().getPhone());
        res.setDoctorId(a.getDoctor().getId());
        res.setDoctorName(a.getDoctor().getFullName());

        // get specialization from doctor profile
        doctorProfileRepository.findByUserId(a.getDoctor().getId())
                .ifPresent(dp ->
                    res.setSpecialization(dp.getSpecialization()));

        res.setAppointmentDate(a.getAppointmentDate());
        res.setAppointmentTime(a.getAppointmentTime());
        res.setStatus(a.getStatus());
        res.setNotes(a.getNotes());
        res.setCreatedAt(a.getCreatedAt());
        return res;
    }
}