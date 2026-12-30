
package com.campuscare.controller;

import com.campuscare.dto.OfficerUpdateRequest;
import com.campuscare.entity.Grievance;
import com.campuscare.repository.GrievanceRepository;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/officer")
public class OfficerController {

    private final GrievanceRepository grievanceRepository;

    private static final Set<String> VALID_STATUSES = Set.of(
        "SUBMITTED",
        "IN_PROGRESS",
        "RESOLVED",
        "REJECTED"
    );

    public OfficerController(GrievanceRepository grievanceRepository) {
        this.grievanceRepository = grievanceRepository;
    }

    // View grievances assigned to the logged-in officer
    @GetMapping("/grievances")
    public ResponseEntity<?> getAssignedGrievances(
            org.springframework.security.core.Authentication authentication) {

        String email = authentication.getName();

        List<Map<String, Object>> grievances = grievanceRepository.findAll()
            .stream()
            .filter(g -> g.getAssignedOfficer() != null
                && email.equals(g.getAssignedOfficer().getEmail()))
            .map(g -> Map.<String, Object>of(
                "id", g.getId(),
                "grievanceNumber", g.getGrievanceNumber(),
                "subject", g.getSubject(),
                "description", g.getDescription(),
                "category", g.getCategory(),
                "priority", g.getPriority(),
                "status", g.getStatus(),
                "studentName", g.getStudent().getFullName(),
                "officerResponse", g.getOfficerResponse() == null
                    ? "" : g.getOfficerResponse(),
                "internalNotes", g.getInternalNotes() == null
                    ? "" : g.getInternalNotes()
            ))
            .toList();

        return ResponseEntity.ok(grievances);
    }

    // Update status, response and investigation notes
    @PutMapping("/grievances/{id}/update")
    public ResponseEntity<?> updateGrievance(
            @PathVariable Long id,
            @Valid @RequestBody OfficerUpdateRequest request,
            org.springframework.security.core.Authentication authentication) {

        String email = authentication.getName();

        Grievance grievance = grievanceRepository.findById(id)
            .orElse(null);

        if (grievance == null) {
            return ResponseEntity.notFound().build();
        }

        if (grievance.getAssignedOfficer() == null
                || !email.equals(grievance.getAssignedOfficer().getEmail())) {
            return ResponseEntity.status(403).body(
                Map.of("message", "This grievance is not assigned to you")
            );
        }

        String status = request.getStatus().trim().toUpperCase();

        if (!VALID_STATUSES.contains(status)) {
            return ResponseEntity.badRequest().body(
                Map.of("message", "Invalid grievance status")
            );
        }

        grievance.setStatus(status);
        grievance.setOfficerResponse(request.getOfficerResponse());
        grievance.setInternalNotes(request.getInternalNotes());

        grievanceRepository.save(grievance);

        return ResponseEntity.ok(Map.of(
            "message", "Grievance updated successfully",
            "grievanceNumber", grievance.getGrievanceNumber(),
            "status", grievance.getStatus()
        ));
    }
}
