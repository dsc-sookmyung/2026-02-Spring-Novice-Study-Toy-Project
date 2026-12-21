package team.gdgocspring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.gdgocspring.domain.Study;

import java.util.List;

public interface StudyRepository extends JpaRepository<Study, Integer> {
    List<Study> findByTitleContaining(String keyword);
    List<Study> findByIsClosed(boolean isClosed);
    List<Study> findByIsClosedAndTitleContaining(boolean isClosed, String keyword);
}
