
package com.campuscare.service;

import com.campuscare.dto.RegistrationRequest;
import com.campuscare.dto.LoginRequest;
import com.campuscare.entity.User;
import com.campuscare.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Student Registration
    public User registerStudent(RegistrationRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                "Email is already registered"
            );
        }

        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(
            passwordEncoder.encode(request.getPassword())
        );

        // Public registration always creates a Student.
        user.setRole("STUDENT");

        return userRepository.save(user);
    }

    // Login for Student, Admin and Officer
    public User loginUser(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Invalid email or password"
                )
            );

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {

            throw new IllegalArgumentException(
                "Invalid email or password"
            );
        }

        return user;
    }

    // Compatibility with existing controller calls
    public User loginStudent(LoginRequest request) {
        return loginUser(request);
    }
}
