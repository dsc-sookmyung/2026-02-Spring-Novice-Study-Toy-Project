package team.gdgocspring.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.StudyApplication;
import team.gdgocspring.domain.User;

import java.util.List;
import java.util.Optional;

public interface StudyApplicationRepository extends JpaRepository<StudyApplication, Integer> {


    // 중복 신청 방지용 (특정 상태 제외 또는 특정 상태 존재 여부 확인)
    boolean existsByStudyAndApplicantAndStatusIn(Study study, User applicant, List<ApplicationStatus> statuses);

    // 상세 페이지에서 현재 유저의 활성 신청 내역 조회 (취소 버튼/상태 표시용)
    Optional<StudyApplication> findFirstByStudyAndApplicantAndStatusInOrderByAppliedAtDesc(
            Study study, User applicant, List<ApplicationStatus> statuses
    );
    // 마이페이지: 본인의 전체 참가 신청 내역 조회 (최신순)
    @EntityGraph(attributePaths = {"study"})
    List<StudyApplication> findByApplicantOrderByAppliedAtDesc(User applicant);

    // 현재 승인된 인원 수 계산 (정원 마감 체크 및 마이페이지 표시용)
    int countByStudyAndStatus(Study study, ApplicationStatus status);

    // 특정 스터디의 전체 신청 내역을 최신순으로 조회
    @EntityGraph(attributePaths = {"applicant"})
    List<StudyApplication> findByStudyOrderByAppliedAtDesc(Study study);

    // 특정 스터디의 특정 상태 신청 내역을 최신순으로 조회
    @EntityGraph(attributePaths = {"applicant"})
    List<StudyApplication> findByStudyAndStatusOrderByAppliedAtDesc(Study study, ApplicationStatus status);

    //(study, applicant) 조합으로 기존행 하나 가져오는 메서드
    Optional<StudyApplication> findByStudyAndApplicant(Study study, User applicant);
}