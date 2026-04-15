package com.abhishek.hospitalManagement.prescription;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrescriptionRepository
        extends JpaRepository<PrescriptionItem, Long> {

    List<PrescriptionItem> findByAppointmentId(Long appointmentId);
}