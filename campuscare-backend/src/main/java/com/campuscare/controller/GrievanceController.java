
package com.campuscare.controller;

import com.campuscare.dto.GrievanceRequest;
import com.campuscare.entity.Grievance;
import com.campuscare.service.GrievanceService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grievances")
public class GrievanceController {

    private final GrievanceService grievanceService;

    public GrievanceController(GrievanceService grievanceService) {
        this.grievanceService = grievanceService;
    }

    // Submit a new grievance
    @PostMapping
    public ResponseEntity<?> submitGrievance(
            @Valid @RequestBody GrievanceRequest request,
            Principal principal) {

        try {
            Grievance grievance = grievanceService.submitGrievance(
                request, principal.getName()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Grievance submitted successfully",
                "id", grievance.getId(),
                "grievanceNumber", grievance.getGrievanceNumber(),
                "subject", grievance.getSubject(),
                "category", grievance.getCategory(),
                "priority", grievance.getPriority(),
                "status", grievance.getStatus(),
                "createdAt", grievance.getCreatedAt().toString()
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                Map.of("message", e.getMessage())
            );
        }
    }

    // View grievances submitted by the logged-in student
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getMyGrievances(
            Principal principal) {

        List<Map<String, Object>> grievances =
            grievanceService.getStudentGrievances(principal.getName())
                .stream()
                .map(g -> Map.<String, Object>of(
                    "id", g.getId(),
                    "grievanceNumber", g.getGrievanceNumber(),
                    "subject", g.getSubject(),
                    "description", g.getDescription(),
                    "category", g.getCategory(),
                    "priority", g.getPriority(),
                    "status", g.getStatus(),
                    "officerResponse",
                        g.getOfficerResponse() == null
                            ? "" : g.getOfficerResponse(),
                    "createdAt", g.getCreatedAt().toString(),
                    "updatedAt",
                        g.getUpdatedAt() == null
                            ? "" : g.getUpdatedAt().toString()
                ))
                .toList();

        return ResponseEntity.ok(grievances);
    }

    @PutMapping("/{id}/reopen")
    public ResponseEntity<?> reopenGrievance(
            @PathVariable Long id,
            Principal principal) {

        try {
            Grievance grievance =
                grievanceService.reopenGrievance(
                    id, principal.getName()
                );

            return ResponseEntity.ok(Map.of(
                "message", "Grievance reopened successfully",
                "grievanceNumber", grievance.getGrievanceNumber(),
                "status", grievance.getStatus()
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                Map.of("message", e.getMessage())
            );
        }
    }

}
