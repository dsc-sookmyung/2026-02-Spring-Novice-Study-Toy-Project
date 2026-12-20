package team.gdgocspring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.Study;
import team.gdgocspring.repository.ApplicationRepository;

@Service
@RequiredArgsConstructor
public class StudyRecruitmentService {

    private final ApplicationRepository applicationRepository;

    // 현재 참여 인원 계산
    @Transactional(readOnly = true)
    public long getCurrentParticipants(Long studyId) {
        return 1 + applicationRepository.countByStudyIdAndStatus(
                studyId, ApplicationStatus.APPROVED);
    }

    // 승인 전 모집 정원 확인
    public void validateApproval(Study study) {
        if (getCurrentParticipants(study.getId()) >= study.getCapacity()) {
            throw new IllegalStateException("모집 정원이 모두 찼습니다.");
        }
    }

    // 정원 충족 시 모집 마감
    public void closeIfFull(Study study) {
        if (getCurrentParticipants(study.getId()) >= study.getCapacity()) {
            study.closeRecruitment();
        }
    }
}