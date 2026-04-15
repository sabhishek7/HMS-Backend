package com.abhishek.hospitalManagement.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Way 1: Method name query
    // Spring reads "findByUsername" and generates:
    // SELECT * FROM users WHERE username = ?
    Optional<User> findByUsername(String username);

    // Used during registration to check duplicates
    // SELECT COUNT(*) > 0 WHERE username = ?
    boolean existsByUsername(String username);

    // Used to check duplicate email
    boolean existsByEmail(String email);
}