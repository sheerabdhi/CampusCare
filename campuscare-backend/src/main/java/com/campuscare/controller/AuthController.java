
package com.campuscare.controller;

import com.campuscare.dto.RegistrationRequest;
import com.campuscare.dto.LoginRequest;
import com.campuscare.entity.User;
import com.campuscare.service.UserService;
import com.campuscare.service.JwtService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    // Student Registration
    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(
            @Valid @RequestBody RegistrationRequest request) {

        try {
            User user = userService.registerStudent(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Student registered successfully",
                "id", user.getId(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "role", user.getRole()
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", e.getMessage()));
        }
    }

    // Login for all account types
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @Valid @RequestBody LoginRequest request) {

        try {
            User user = userService.loginUser(request);

            String token = jwtService.generateToken(user.getEmail());

            return ResponseEntity.ok(Map.of(
                "message", "Login successful",
                "token", token,
                "id", user.getId(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "role", user.getRole()
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", e.getMessage()));
        }
    }
}
