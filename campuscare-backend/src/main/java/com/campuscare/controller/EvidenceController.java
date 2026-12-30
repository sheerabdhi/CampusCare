
package com.campuscare.controller;

import com.campuscare.entity.Evidence;
import com.campuscare.service.EvidenceService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evidence")
public class EvidenceController {

    private final EvidenceService evidenceService;

    public EvidenceController(EvidenceService evidenceService) {
        this.evidenceService = evidenceService;
    }

    @PostMapping("/{grievanceId}/upload")
    public ResponseEntity<?> uploadEvidence(
            @PathVariable Long grievanceId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        try {
            Evidence evidence = evidenceService.uploadEvidence(
                grievanceId,
                authentication.getName(),
                file
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Evidence uploaded successfully",
                "evidenceId", evidence.getId(),
                "filename", evidence.getOriginalFilename(),
                "size", evidence.getFileSize(),
                "sha256", evidence.getSha256(),
                "uploadedAt", evidence.getUploadedAt().toString()
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                Map.of("message", e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                Map.of("message", "Unable to upload evidence")
            );
        }
    }

    @GetMapping("/{grievanceId}")
    public ResponseEntity<?> getEvidence(
            @PathVariable Long grievanceId,
            Authentication authentication) {

        try {
            List<Map<String, Object>> result =
                evidenceService.getEvidence(
                    grievanceId,
                    authentication.getName()
                ).stream().map(e -> Map.<String, Object>of(
                    "id", e.getId(),
                    "filename", e.getOriginalFilename(),
                    "size", e.getFileSize(),
                    "sha256", e.getSha256(),
                    "uploadedAt", e.getUploadedAt().toString()
                )).toList();

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                Map.of("message", e.getMessage())
            );
        }
    }
}
