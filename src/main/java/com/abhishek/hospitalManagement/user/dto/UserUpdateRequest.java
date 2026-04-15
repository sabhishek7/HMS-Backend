package com.abhishek.hospitalManagement.user.dto;

import com.abhishek.hospitalManagement.user.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    private String email;

    @NotNull(message = "Role is required")
    private Role role;

    // No @NotBlank here — password is optional on update
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;  // only validate length IF provided
}