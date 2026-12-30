
package com.campuscare.service;

import com.campuscare.dto.GrievanceRequest;
import com.campuscare.entity.Grievance;
import com.campuscare.entity.User;
import com.campuscare.repository.GrievanceRepository;
import com.campuscare.repository.UserRepository;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class GrievanceService {

    private final GrievanceRepository grievanceRepository;
    private final UserRepository userRepository;

    private static final Set<String> CATEGORIES = Set.of(
        "ACADEMICS", "INFRASTRUCTURE", "HOSTEL",
        "TRANSPORT", "HARASSMENT", "EXAMINATION", "OTHER"
    );

    public GrievanceService(
            GrievanceRepository grievanceRepository,
            UserRepository userRepository) {
        this.grievanceRepository = grievanceRepository;
        this.userRepository = userRepository;
    }

    public Grievance submitGrievance(
            GrievanceRequest request, String email) {

        User student = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new IllegalArgumentException("Student account not found"));

        String category = request.getCategory().trim().toUpperCase();

        if (!CATEGORIES.contains(category)) {
            throw new IllegalArgumentException("Invalid grievance category");
        }

        Grievance grievance = new Grievance();

        String grievanceNumber;

        do {
            grievanceNumber = "CC-" +
                UUID.randomUUID().toString()
                    .substring(0, 8).toUpperCase();
        } while (grievanceRepository.existsByGrievanceNumber(grievanceNumber));

        grievance.setGrievanceNumber(grievanceNumber);
        grievance.setSubject(request.getSubject().trim());
        grievance.setDescription(request.getDescription().trim());
        grievance.setCategory(category);
        grievance.setPriority("MEDIUM");
        grievance.setStatus("SUBMITTED");
        grievance.setStudent(student);

        return grievanceRepository.save(grievance);
    }

    public List<Grievance> getStudentGrievances(String email) {

        User student = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new IllegalArgumentException("Student account not found"));

        return grievanceRepository
            .findByStudentIdOrderByCreatedAtDesc(student.getId());
    }

    // Student requests reopening of a resolved grievance
    public Grievance reopenGrievance(Long id, String email) {

        User student = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new IllegalArgumentException("Student account not found"));

        Grievance grievance = grievanceRepository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("Grievance not found"));

        if (!grievance.getStudent().getId().equals(student.getId())) {
            throw new IllegalArgumentException(
                "You cannot reopen another student's grievance");
        }

        if (!"RESOLVED".equals(grievance.getStatus())) {
            throw new IllegalArgumentException(
                "Only resolved grievances can be reopened");
        }

        grievance.setStatus("SUBMITTED");
        grievance.setOfficerResponse(
            "Student requested reopening. Further investigation required."
        );

        return grievanceRepository.save(grievance);
    }
}
