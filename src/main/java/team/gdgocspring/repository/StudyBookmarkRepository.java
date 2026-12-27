package team.gdgocspring.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.StudyBookmark;
import team.gdgocspring.domain.User;

import java.util.List;
import java.util.Optional;

public interface StudyBookmarkRepository extends JpaRepository<StudyBookmark, Integer> {

    boolean existsByStudyAndUser(Study study, User user);

    Optional<StudyBookmark> findByStudyAndUser(Study study, User user);

    @EntityGraph(attributePaths = {"study"})
    List<StudyBookmark> findByUserOrderByCreatedAtDesc(User user);

    void deleteByStudy(Study study);
}