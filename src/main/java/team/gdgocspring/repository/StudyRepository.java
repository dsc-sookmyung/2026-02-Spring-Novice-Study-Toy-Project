package team.gdgocspring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.gdgocspring.domain.Study;

import java.util.List;

public interface StudyRepository extends JpaRepository<Study, Long> {
    List<Study> findByLeaderId(String leaderId);
}
