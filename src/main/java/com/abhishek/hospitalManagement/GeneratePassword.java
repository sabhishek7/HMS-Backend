package com.abhishek.hospitalManagement;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GeneratePassword {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("admin123");
        System.out.println("Hash: " + hash);

        // Also verify it works
        boolean matches = encoder.matches("admin123", hash);
        System.out.println("Matches: " + matches);
    }
}