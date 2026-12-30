
package com.campuscare.service;

import com.campuscare.entity.Evidence;
import com.campuscare.entity.Grievance;
import com.campuscare.entity.User;
import com.campuscare.repository.EvidenceRepository;
import com.campuscare.repository.GrievanceRepository;
import com.campuscare.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import java.util.List;
import java.util.Set;

@Service
public class EvidenceService {

    private final EvidenceRepository evidenceRepository;
    private final GrievanceRepository grievanceRepository;
    private final UserRepository userRepository;

    @Value("${campuscare.upload-dir:uploads/evidence}")
    private String uploadDirectory;

    private static final long MAX_SIZE = 10 * 1024 * 1024;

    private static final Set<String> ALLOWED_TYPES =
        Set.of("pdf", "png", "jpg", "jpeg");

    public EvidenceService(
            EvidenceRepository evidenceRepository,
            GrievanceRepository grievanceRepository,
            UserRepository userRepository) {

        this.evidenceRepository = evidenceRepository;
        this.grievanceRepository = grievanceRepository;
        this.userRepository = userRepository;
    }

    public Evidence uploadEvidence(
            Long grievanceId,
            String email,
            MultipartFile file) throws Exception {

        User student = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new IllegalArgumentException("Student not found"));

        Grievance grievance = grievanceRepository.findById(grievanceId)
            .orElseThrow(() ->
                new IllegalArgumentException("Grievance not found"));

        if (!grievance.getStudent().getId().equals(student.getId())) {
            throw new IllegalArgumentException(
                "You cannot upload evidence to another student's grievance");
        }

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file");
        }

        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException(
                "File size must not exceed 10 MB");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null || originalName.isBlank()) {
            throw new IllegalArgumentException("Invalid filename");
        }

        originalName = originalName.replace("\\", "/");
        originalName = Paths.get(originalName).getFileName().toString();

        String extension = originalName.substring(
            originalName.lastIndexOf('.') + 1
        ).toLowerCase(Locale.ROOT);

        if (!ALLOWED_TYPES.contains(extension)) {
            throw new IllegalArgumentException(
                "Only PDF, PNG, JPG and JPEG files are allowed");
        }

        String contentType = file.getContentType();

        String expectedType = switch (extension) {
            case "pdf" -> "application/pdf";
            case "png" -> "image/png";
            case "jpg", "jpeg" -> "image/jpeg";
            default -> "";
        };

        if (contentType == null ||
                !expectedType.equalsIgnoreCase(contentType)) {
            throw new IllegalArgumentException(
                "File content type does not match its extension");
        }

        byte[] bytes = file.getBytes();

        String hash = HexFormat.of().formatHex(
            MessageDigest.getInstance("SHA-256").digest(bytes)
        );

        String storedName = UUID.randomUUID() + "." + extension;

        Path directory = Paths.get(uploadDirectory)
            .toAbsolutePath().normalize();

        Files.createDirectories(directory);

        Path destination = directory.resolve(storedName).normalize();

        if (!destination.startsWith(directory)) {
            throw new IllegalArgumentException("Invalid file path");
        }

        Files.write(
            destination,
            bytes,
            StandardOpenOption.CREATE_NEW
        );

        Evidence evidence = new Evidence();
        evidence.setGrievance(grievance);
        evidence.setOriginalFilename(originalName);
        evidence.setStoredFilename(storedName);
        evidence.setContentType(contentType);
        evidence.setFileSize(file.getSize());
        evidence.setSha256(hash);

        return evidenceRepository.save(evidence);
    }

    public List<Evidence> getEvidence(Long grievanceId, String email) {

        User student = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new IllegalArgumentException("Student not found"));

        Grievance grievance = grievanceRepository.findById(grievanceId)
            .orElseThrow(() ->
                new IllegalArgumentException("Grievance not found"));

        if (!grievance.getStudent().getId().equals(student.getId())) {
            throw new IllegalArgumentException(
                "You cannot access another student's evidence");
        }

        return evidenceRepository
            .findByGrievanceIdOrderByUploadedAtDesc(grievanceId);
    }
}
