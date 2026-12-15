package team.gdgocspring.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.User;
import team.gdgocspring.repository.StudyRepository;

import java.util.List;

@Service
public class StudyService {
    private final StudyRepository studies;
    public StudyService(StudyRepository studies) {
        this.studies = studies;
    }

    // 등록 메서드
    @Transactional
    public Study createStudy(String title, String description, int capacity, User owner) {
        // 정원 검사
        if (capacity <= 0) {
            throw new IllegalArgumentException();
        }
        // Study 객체 생성
        Study study = new Study(title, description, capacity, owner);
        // Repository를 이용해 저장
        // 저장된 Study 반환
        return studies.save(study);
    }

    // 전체 조회 메서드
    @Transactional(readOnly = true)
    public List<Study> getAllStudies() {
        // Repository에서 모든 Study 조회 후 반환
        return studies.findAll();
    }

    // 상세 조회 메서드
    @Transactional(readOnly = true)
    public Study getStudy(Integer studyId) {
        // studyId로 조회
        // 해당 스터디가 없을 경우 예외 처리
        return studies.findById(studyId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 스터디입니다."));
    }

    // 검색, 필터링 메서드
    @Transactional(readOnly = true)
    public List<Study> searchStudies(String keyword, String status) {
        // 검색어 존재 여부
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        // 모집 상태가 지정되어 있는지
        boolean hasStatus = "open".equals(status) || "closed".equals(status);
        // 모집 마감 상태인지
        boolean isClosed = "closed".equals(status);

        // 검색어 X + 모집 상태 지정 X
        if (!hasKeyword && !hasStatus) {
            return studies.findAll();
        }
        // 검색어 O + 모집 상태 지정 X
        if (hasKeyword && !hasStatus) {
            return studies.findByTitleContaining(keyword);
        }
        // 검색어 X + 모집 상태 지정 O
        if (!hasKeyword && hasStatus) {
            return studies.findByIsClosed(isClosed);
        }
        // 검색어 O + 모집 상태 지정 O
        return studies.findByIsClosedAndTitleContaining(isClosed, keyword);
    }

    // 수정 메서드
    @Transactional
    public void updateStudy(Integer studyId, String title, String description, int capacity, User currentUser) {
        Study study = getStudy(studyId);

        // 1. 스터디장(작성자) 권한 검증
        if (!study.getOwner().getGoogleSubject().equals(currentUser.getGoogleSubject())) {
            throw new IllegalArgumentException("스터디장만 수정할 수 있습니다.");
        }

        // 2. 모집 정원 검증 (현재 참여 인원: 스터디장 본인 1명 기준)
        int currentParticipantCount = 1;
        study.update(title, description, capacity, currentParticipantCount);
    }

    // 삭제 메서드
    @Transactional
    public void deleteStudy(Integer studyId, User currentUser) {
        Study study = getStudy(studyId);

        // 1. 스터디장(작성자) 권한 검증
        if (!study.getOwner().getGoogleSubject().equals(currentUser.getGoogleSubject())) {
            throw new IllegalArgumentException("스터디장만 삭제할 수 있습니다.");
        }

        // 2. 삭제 실행
        studies.delete(study);
    }
}
