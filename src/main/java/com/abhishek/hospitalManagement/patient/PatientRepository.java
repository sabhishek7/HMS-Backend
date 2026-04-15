package com.abhishek.hospitalManagement.patient;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    // Find by reg number — used in search by reg number
    Optional<Patient> findByRegNumber(String regNumber);

    // Check duplicate phone before registering
    boolean existsByPhone(String phone);

    // Filter patients by type (OPD or IPD)
    // Page = paginated result (not all records at once)
    // Pageable = carries page number, size, sort info
    Page<Patient> findByPatientType(PatientType patientType, Pageable pageable);
   // List<Patient> findByPatientType(PatientType patientType);
    // Custom search — name OR phone OR reg number
    // JPQL uses class name 'Patient' not table name 'patients'
    // LOWER() makes search case-insensitive
    @Query("""
        SELECT p FROM Patient p
        WHERE LOWER(p.fullName) LIKE LOWER(CONCAT('%', :query, '%'))
           OR p.phone LIKE CONCAT('%', :query, '%')
           OR p.regNumber LIKE CONCAT('%', :query, '%')
    """)
    Page<Patient> searchPatients(@Param("query") String query, Pageable pageable);
}