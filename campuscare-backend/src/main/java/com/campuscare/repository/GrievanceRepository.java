
package com.campuscare.repository;

import com.campuscare.entity.Grievance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
public interface GrievanceRepository extends JpaRepository<Grievance, Long> {
List<Grievance> findByStatusNotAndCreatedAtBefore(String status, LocalDateTime date);
    List<Grievance> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    Optional<Grievance> findByGrievanceNumber(String grievanceNumber);

    boolean existsByGrievanceNumber(String grievanceNumber);
}
