
package team.gdgocspring.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import team.gdgocspring.domain.Study;

import java.util.List;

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
}
