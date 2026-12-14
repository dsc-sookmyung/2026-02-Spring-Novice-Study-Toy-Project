package team.gdgocspring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import team.gdgocspring.domain.Application;
import team.gdgocspring.domain.ApplicationStatus;

import java.util.List;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    // 로그인한 사용자의 신청 내역 조회
    @Query("SELECT a FROM Application a JOIN FETCH a.study " +
            "WHERE a.user.googleSubject = :userId " +
            "ORDER BY a.createdAt DESC")
    List<Application> findMyApplications(
            @Param("userId") String userId);

    // 로그인한 사용자의 신청 내역을 상태별로 조회
    @Query("SELECT a FROM Application a JOIN FETCH a.study " +
            "WHERE a.user.googleSubject = :userId " +
            "AND a.status = :status " +
            "ORDER BY a.createdAt DESC")
    List<Application> findMyApplicationsByStatus(
            @Param("userId") String userId,
            @Param("status") ApplicationStatus status);
}