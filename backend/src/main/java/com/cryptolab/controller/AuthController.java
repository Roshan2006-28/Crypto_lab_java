package com.cryptolab.controller;

import com.cryptolab.dto.AuthDTOs;
import com.cryptolab.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AUTH CONTROLLER
 * POST /api/auth/register  — create new user account
 * POST /api/auth/login     — authenticate and receive JWT token
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthDTOs.RegisterRequest request) {
        try {
            if (request.getName() == null || request.getName().isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Name is required"));
            if (request.getEmail() == null || request.getEmail().isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            if (request.getUsername() == null || request.getUsername().isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Username is required"));
            if (request.getPassword() == null || request.getPassword().length() < 4)
                return ResponseEntity.badRequest().body(Map.of("error", "Password must be at least 4 characters"));

            AuthDTOs.AuthResponse response = userService.register(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthDTOs.LoginRequest request) {
        try {
            if (request.getUsername() == null || request.getPassword() == null)
                return ResponseEntity.badRequest().body(Map.of("error", "Username and password required"));

            AuthDTOs.AuthResponse response = userService.login(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }
}
