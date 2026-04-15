package com.abhishek.hospitalManagement.appointment;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {

    // Doctor sees today's list
    List<Appointment> findByDoctorIdAndAppointmentDate(
            Long doctorId, LocalDate date);

    // All appointments for a patient
    List<Appointment> findByPatientId(Long patientId);

    // All appointments for a date
    List<Appointment> findByAppointmentDate(LocalDate date);
}