package com.abhishek.hospitalManagement.billing;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {
    Optional<Bill> findByAppointmentId(Long appointmentId);
    boolean existsByAppointmentId(Long appointmentId);
}