package com.abhishek.hospitalManagement.medicine;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    // only active medicines
    List<Medicine> findByActiveTrue();

    // search by name for doctor's prescription search
    @Query("SELECT m FROM Medicine m WHERE " +
           "LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "AND m.active = true")
    List<Medicine> searchByName(@Param("keyword") String keyword);

    boolean existsByNameIgnoreCase(String name);
}