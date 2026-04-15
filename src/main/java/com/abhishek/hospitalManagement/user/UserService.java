package com.abhishek.hospitalManagement.user;

import com.abhishek.hospitalManagement.doctor.DoctorProfile;
import com.abhishek.hospitalManagement.doctor.DoctorProfileRepository;
import com.abhishek.hospitalManagement.nurse.NurseProfile;
import com.abhishek.hospitalManagement.nurse.NurseProfileRepository;
import com.abhishek.hospitalManagement.user.dto.UserCreateRequest;
import com.abhishek.hospitalManagement.user.dto.UserResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.abhishek.hospitalManagement.user.dto.UserUpdateRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final DoctorProfileRepository doctorProfileRepository;
    private final NurseProfileRepository nurseProfileRepository;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Create new user — Admin only
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException(
                    "Username already exists: " + request.getUsername());
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role(request.getRole())
                .active(true)
                .build();

        User saved = userRepository.save(user);

        // Auto-create profile based on role
        if (request.getRole() == Role.DOCTOR) {
            DoctorProfile profile = DoctorProfile.builder()
                    .user(saved)
                    .specialization(request.getSpecialization())
                    .qualification(request.getQualification())
                    .experienceYears(request.getExperienceYears())
                    .consultationFee(request.getConsultationFee()
                            != null ? request.getConsultationFee() : BigDecimal.ZERO)
                    .build();
            doctorProfileRepository.save(profile);
        }

        if (request.getRole() == Role.NURSE) {
            NurseProfile profile = NurseProfile.builder()
                    .user(saved)
                    .department(request.getDepartment())
                    .serviceFee(request.getServiceFee()
                            != null ? request.getServiceFee() : BigDecimal.ZERO)
                    .build();
            nurseProfileRepository.save(profile);
        }

        return toResponse(saved);
    }

    // Get all users
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // Get user by ID
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found with id: " + id));
        return toResponse(user);
    }

    // Update user details
    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found with id: " + id));

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());

        // Only update password if provided AND not empty
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return toResponse(userRepository.save(user));
    }
    // Toggle active/inactive
    @Transactional
    public UserResponse toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found with id: " + id));

        // Flip the active status
        user.setActive(!user.isActive());

        return toResponse(userRepository.save(user));
    }

    // ── Private Helper ────────────────────────────

    private UserResponse toResponse(User user) {
        UserResponse res = new UserResponse();
        res.setId(user.getId());
        res.setFullName(user.getFullName());
        res.setUsername(user.getUsername());
        res.setEmail(user.getEmail());
        res.setRole(user.getRole());
        res.setActive(user.isActive());
        res.setCreatedAt(user.getCreatedAt());
        return res;
    }
}