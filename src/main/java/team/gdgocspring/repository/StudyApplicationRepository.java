package team.gdgocspring.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.StudyApplication;

import java.util.List;
import java.util.Optional;

public interface StudyApplicationRepository
        extends JpaRepository<StudyApplication, Long> {

    Optional<StudyApplication>
    findByStudy_IdAndUser_GoogleSubject(
            Long studyId, String googleSubject);

    long countByStudy_IdAndStatus(
            Long studyId, ApplicationStatus status);

    void deleteByStudy_Id(Long studyId);

    List<StudyApplication> findByUser_GoogleSubjectOrderByCreatedAtDesc(String googleSubject);

    @EntityGraph(attributePaths = {"user"})
    List<StudyApplication> findAllByStudy_IdOrderByCreatedAtAsc(Long studyId);

    @EntityGraph(attributePaths = {"user"})
    List<StudyApplication> findAllByStudy_IdAndStatusOrderByCreatedAtAsc(
            Long studyId, ApplicationStatus status);

    Optional<StudyApplication> findByIdAndStudy_Id(Long applicationId, Long studyId);
}