package com.abhishek.hospitalManagement.nurse;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NurseProfileRepository
        extends JpaRepository<NurseProfile, Long> {

    Optional<NurseProfile> findByUserId(Long userId);
}