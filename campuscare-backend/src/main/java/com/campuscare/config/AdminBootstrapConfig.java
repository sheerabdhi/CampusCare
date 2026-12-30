
package com.campuscare.config;

import com.campuscare.entity.User;
import com.campuscare.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrapConfig {

    @Value("${campuscare.admin.name:}")
    private String adminName;

    @Value("${campuscare.admin.email:}")
    private String adminEmail;

    @Value("${campuscare.admin.password:}")
    private String adminPassword;

    @Bean
    public CommandLineRunner createInitialAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (adminName.isBlank()
                    || adminEmail.isBlank()
                    || adminPassword.isBlank()) {
                throw new IllegalStateException(
                    "Admin environment variables are missing."
                );
            }

            if (adminPassword.length() < 12) {
                throw new IllegalStateException(
                    "Admin password must contain at least 12 characters."
                );
            }

            String email = adminEmail.trim().toLowerCase();

            User existingUser =
                userRepository.findByEmail(email).orElse(null);

            if (existingUser != null) {

                if (!"ADMIN".equals(existingUser.getRole())) {
                    throw new IllegalStateException(
                        "Admin email already belongs to another role."
                    );
                }

                // TEMPORARY: Reset existing admin password
                existingUser.setPassword(
                    passwordEncoder.encode(adminPassword)
                );

                userRepository.save(existingUser);

                System.out.println(
                    "Admin password updated successfully."
                );

                return;
            }

            User admin = new User();
            admin.setFullName(adminName.trim());
            admin.setEmail(email);
            admin.setPassword(
                passwordEncoder.encode(adminPassword)
            );
            admin.setRole("ADMIN");

            userRepository.save(admin);

            System.out.println(
                "Initial Admin account created successfully."
            );
        };
    }
}
