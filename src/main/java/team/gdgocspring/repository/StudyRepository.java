package team.gdgocspring.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import team.gdgocspring.domain.Study;

import java.util.List;
import java.util.Optional;

public interface StudyRepository extends JpaRepository<Study, Long> {

    // 검색어와 모집 상태에 따른 스터디 조회
    @Query("SELECT s FROM Study s " +
            "WHERE (:keyword = '' " +
            "OR LOWER(s.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(s.content) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:status = '' OR s.recruitmentStatus = :status)")
    List<Study> searchStudies(
            @Param("keyword") String keyword,
            @Param("status") String status,
            Sort sort
    );

    // 스터디 동시 수정 방지
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Study s WHERE s.id = :id")
    Optional<Study> findByIdForUpdate(@Param("id") Long id);
}