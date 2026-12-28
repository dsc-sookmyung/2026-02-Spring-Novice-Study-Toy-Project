package team.gdgocspring.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import team.gdgocspring.domain.Study;

import java.util.List;

public interface StudyRepository extends JpaRepository<Study, Integer> {
    List<Study> findByTitleContaining(String keyword);
    List<Study> findByIsClosed(boolean isClosed);
    List<Study> findByIsClosedAndTitleContaining(boolean isClosed, String keyword);
    //이 쿼리로 스터디 조회 시 DB가 해당 행에 쓰기 잠금을 걺 (다른 승인 요청은 대기)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Study s where s.studyId = :studyId")
    Optional<Study> findByIdForUpdate(@Param("studyId") Integer studyId);
}
