package team.gdgocspring.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.gdgocspring.domain.Study;
import team.gdgocspring.repository.StudyRepository;

@Service
public class StudyUpdateService {

    private final StudyRepository studyRepository;
    private final StudyRecruitmentService recruitmentService;

    public StudyUpdateService(
            StudyRepository studyRepository,
            StudyRecruitmentService recruitmentService) {
        this.studyRepository = studyRepository;
        this.recruitmentService = recruitmentService;
    }

    @Transactional
    public void updateStudy(Long studyId, String googleSubject,
                            String title, String content,
                            Integer capacity, String recruitmentStatus) {

        // 1. 스터디 조회
        Study study = studyRepository.findByIdForUpdate(studyId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "존재하지 않는 스터디입니다."));

        // 2. 수정 권한 확인
        if (!study.getLeader().getGoogleSubject().equals(googleSubject)) {
            throw new IllegalArgumentException(
                    "스터디장만 수정할 수 있습니다.");
        }

        // 3. 입력값 검증
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "스터디 제목을 입력해야 합니다.");
        }

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException(
                    "스터디 내용을 입력해야 합니다.");
        }

        if (capacity == null || capacity < 1) {
            throw new IllegalArgumentException(
                    "모집 정원은 1명 이상이어야 합니다.");
        }

        // 4. 모집 정원 검증
        long currentParticipants =
                recruitmentService.getCurrentParticipants(studyId);

        if (capacity < currentParticipants) {
            throw new IllegalArgumentException(
                    "모집 정원은 현재 참여 인원보다 적을 수 없습니다.");
        }

        // 5. 모집 상태 확인
        if (!"OPEN".equals(recruitmentStatus)
                && !"CLOSED".equals(recruitmentStatus)) {
            throw new IllegalArgumentException(
                    "올바르지 않은 모집 상태입니다.");
        }

        if (capacity == currentParticipants) {
            recruitmentStatus = "CLOSED";
        }

        // 6. 스터디 정보 수정
        study.update(title, content, capacity, recruitmentStatus);
    }
}