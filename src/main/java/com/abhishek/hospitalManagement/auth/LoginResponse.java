package com.abhishek.hospitalManagement.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;      // JWT token → client stores this
    private String role;       // ADMIN, DOCTOR etc
    private String fullName;   // for display in UI
    private Long userId;
}