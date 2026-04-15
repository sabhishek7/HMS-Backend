package com.abhishek.hospitalManagement.labreferral;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LabReferralRepository
        extends JpaRepository<LabReferral, Long> {

    List<LabReferral> findByAppointmentId(Long appointmentId);
}