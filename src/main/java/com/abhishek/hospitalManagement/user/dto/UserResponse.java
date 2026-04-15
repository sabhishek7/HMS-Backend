package com.abhishek.hospitalManagement.user.dto;

import com.abhishek.hospitalManagement.user.Role;
import lombok.Data;
import java.time.LocalDateTime;

// What we send back when someone asks for a user
// Notice: NO password field here

@Data
public class UserResponse {
    private Long id;
    private String fullName;
    private String username;
    private String email;
    private Role role;
    private boolean active;
    private LocalDateTime createdAt;
}