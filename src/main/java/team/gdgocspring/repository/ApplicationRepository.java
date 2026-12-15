package team.gdgocspring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.gdgocspring.domain.Application;
import team.gdgocspring.domain.ApplicationStatus;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    long countByStudyIdAndStatus(Long studyId, ApplicationStatus status);
    List<Application> findByUserIdOrderByCreatedAtDesc(String userid);
}
