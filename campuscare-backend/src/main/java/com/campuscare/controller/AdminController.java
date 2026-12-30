
package com.campuscare.controller;

import com.campuscare.dto.AssignGrievanceRequest;
import com.campuscare.dto.CreateOfficerRequest;
import com.campuscare.dto.UpdatePriorityRequest;
import com.campuscare.entity.Grievance;
import com.campuscare.entity.User;
import com.campuscare.repository.GrievanceRepository;
import com.campuscare.repository.UserRepository;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final GrievanceRepository grievanceRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(
            GrievanceRepository grievanceRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.grievanceRepository = grievanceRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/grievances")
    public List<Map<String, Object>> getAllGrievances() {

        return grievanceRepository.findAll().stream()
            .map(g -> {
                Map<String, Object> grievance = new HashMap<>();

                grievance.put("id", g.getId());
                grievance.put("grievanceNumber", g.getGrievanceNumber());
                grievance.put("subject", g.getSubject());
                grievance.put("description", g.getDescription());
                grievance.put("category", g.getCategory());
                grievance.put("priority", g.getPriority());
                grievance.put("status", g.getStatus());
                grievance.put("studentName", g.getStudent().getFullName());
                grievance.put("studentEmail", g.getStudent().getEmail());

                grievance.put("assignedOfficer",
                    g.getAssignedOfficer() == null
                        ? "Not Assigned"
                        : g.getAssignedOfficer().getFullName());

                grievance.put("createdAt", g.getCreatedAt().toString());

                return grievance;
            })
            .toList();
    }

    @GetMapping("/dashboard")
    public Map<String, Object> getDashboard() {

        List<Grievance> grievances = grievanceRepository.findAll();

        long total = grievances.size();

        long submitted = grievances.stream()
            .filter(g -> "SUBMITTED".equals(g.getStatus()))
            .count();

        long resolved = grievances.stream()
            .filter(g -> "RESOLVED".equals(g.getStatus()))
            .count();

        long inProgress = grievances.stream()
            .filter(g -> "IN_PROGRESS".equals(g.getStatus()))
            .count();

        return Map.of(
            "totalGrievances", total,
            "submitted", submitted,
            "inProgress", inProgress,
            "resolved", resolved
        );
    }

    @PutMapping("/grievances/{id}/assign")
    public ResponseEntity<?> assignGrievance(
            @PathVariable Long id,
            @Valid @RequestBody AssignGrievanceRequest request) {

        Grievance grievance = grievanceRepository.findById(id).orElse(null);

        if (grievance == null) {
            return ResponseEntity.notFound().build();
        }

        String email = request.getOfficerEmail().trim().toLowerCase();

        User officer = userRepository.findByEmail(email).orElse(null);

        if (officer == null || !"OFFICER".equals(officer.getRole())) {
            return ResponseEntity.badRequest().body(
                Map.of("message", "Officer account not found")
            );
        }

        grievance.setAssignedOfficer(officer);
        grievanceRepository.save(grievance);

        return ResponseEntity.ok(Map.of(
            "message", "Grievance assigned successfully",
            "grievanceNumber", grievance.getGrievanceNumber(),
            "officerName", officer.getFullName(),
            "officerEmail", officer.getEmail()
        ));
    }

    @PostMapping("/officers")
    public ResponseEntity<?> createOfficer(
            @Valid @RequestBody CreateOfficerRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(
                Map.of("message", "Email is already registered")
            );
        }

        User officer = new User();
        officer.setFullName(request.getFullName().trim());
        officer.setEmail(email);
        officer.setPassword(passwordEncoder.encode(request.getPassword()));
        officer.setRole("OFFICER");

        userRepository.save(officer);

        return ResponseEntity.ok(Map.of(
            "message", "Officer account created successfully",
            "name", officer.getFullName(),
            "email", officer.getEmail(),
            "role", officer.getRole()
        ));
    }

    @GetMapping("/officers")
    public List<Map<String, Object>> getAllOfficers() {

        return userRepository.findAll().stream()
            .filter(user -> "OFFICER".equals(user.getRole()))
            .map(user -> Map.<String, Object>of(
                "id", user.getId(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "role", user.getRole()
            ))
            .toList();
    }

    @PutMapping("/grievances/{id}/priority")
    public ResponseEntity<?> updatePriority(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePriorityRequest request) {

        Grievance grievance = grievanceRepository.findById(id).orElse(null);

        if (grievance == null) {
            return ResponseEntity.notFound().build();
        }

        String priority = request.getPriority().trim().toUpperCase();

        if (!List.of("LOW", "MEDIUM", "HIGH", "CRITICAL").contains(priority)) {
            return ResponseEntity.badRequest().body(
                Map.of("message", "Invalid priority value")
            );
        }

        grievance.setPriority(priority);
        grievanceRepository.save(grievance);

        return ResponseEntity.ok(Map.of(
            "message", "Priority updated successfully",
            "grievanceNumber", grievance.getGrievanceNumber(),
            "priority", grievance.getPriority()
        ));
    }

    @GetMapping("/analytics")
    public Map<String, Object> getAnalytics() {

        List<Grievance> grievances = grievanceRepository.findAll();

        Map<String, Long> categoryStats = grievances.stream()
            .collect(Collectors.groupingBy(
                Grievance::getCategory,
                Collectors.counting()
            ));

        Map<String, Long> priorityStats = grievances.stream()
            .collect(Collectors.groupingBy(
                Grievance::getPriority,
                Collectors.counting()
            ));

        Map<String, Long> statusStats = grievances.stream()
            .collect(Collectors.groupingBy(
                Grievance::getStatus,
                Collectors.counting()
            ));

        return Map.of(
            "totalGrievances", grievances.size(),
            "categoryStats", categoryStats,
            "priorityStats", priorityStats,
            "statusStats", statusStats
        );
    }

    @GetMapping("/escalations")
    public Map<String, Object> getEscalations() {

        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);

        List<Grievance> delayed =
            grievanceRepository.findByStatusNotAndCreatedAtBefore(
                "RESOLVED", cutoff
            );

        return Map.of(
            "totalDelayed", delayed.size(),
            "delayedGrievances", delayed.stream().map(g ->
                Map.of(
                    "id", g.getId(),
                    "grievanceNumber", g.getGrievanceNumber(),
                    "subject", g.getSubject(),
                    "status", g.getStatus(),
                    "priority", g.getPriority(),
                    "createdAt", g.getCreatedAt().toString()
                )
            ).toList()
        );
    }

}
