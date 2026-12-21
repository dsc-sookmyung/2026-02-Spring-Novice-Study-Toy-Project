package team.gdgocspring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import team.gdgocspring.domain.Application;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.User;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    // 시은: 중복 신청 확인
    Optional<Application> findByUserAndStudy(
            User user,
            Study study
    );

    // 수인: 내 신청 내역 전체 조회
    @Query("SELECT a FROM Application a JOIN FETCH a.study " +
            "WHERE a.user.googleSubject = :userId " +
            "ORDER BY a.createdAt DESC")
    List<Application> findMyApplications(
            @Param("userId") String userId
    );

    // 수인: 신청 상태별 조회
    @Query("SELECT a FROM Application a JOIN FETCH a.study " +
            "WHERE a.user.googleSubject = :userId " +
            "AND a.status = :status " +
            "ORDER BY a.createdAt DESC")
    List<Application> findMyApplicationsByStatus(
            @Param("userId") String userId,
            @Param("status") ApplicationStatus status
    );

    // 수인: 승인된 신청자 수 조회
    long countByStudyIdAndStatus(
            Long studyId,
            ApplicationStatus status
    );

    // 수인: 최종 참여자 조회
    @Query("SELECT a FROM Application a JOIN FETCH a.user " +
            "WHERE a.study.id = :studyId " +
            "AND a.status = :status " +
            "ORDER BY a.createdAt ASC")
    List<Application> findParticipants(
            @Param("studyId") Long studyId,
            @Param("status") ApplicationStatus status
    );

    // 수인: 스터디 삭제 시 신청 내역 삭제
    @Modifying
    @Query("DELETE FROM Application a WHERE a.study.id = :studyId")
    void deleteApplicationsByStudyId(@Param("studyId") Long studyId);

    // 시은: 스터디별 전체 신청자 조회
    @Query("SELECT a FROM Application a JOIN FETCH a.user " +
            "WHERE a.study.id = :studyId " +
            "ORDER BY a.createdAt DESC")
    List<Application> findApplicantsByStudyId(
            @Param("studyId") Long studyId
    );

    // 시은: 스터디별 신청 상태 필터링
    @Query("SELECT a FROM Application a JOIN FETCH a.user " +
            "WHERE a.study.id = :studyId " +
            "AND a.status = :status " +
            "ORDER BY a.createdAt DESC")
    List<Application> findApplicantsByStudyIdAndStatus(
            @Param("studyId") Long studyId,
            @Param("status") ApplicationStatus status
    );
}