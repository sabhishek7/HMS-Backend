package com.abhishek.hospitalManagement.labtest;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface LabTestRepository extends JpaRepository<LabTest, Long> {

    List<LabTest> findByActiveTrue();

    List<LabTest> findByCategoryAndActiveTrue(String category);

    @Query("SELECT l FROM LabTest l WHERE " +
           "LOWER(l.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "AND l.active = true")
    List<LabTest> searchByName(@Param("keyword") String keyword);

    boolean existsByNameIgnoreCase(String name);
}