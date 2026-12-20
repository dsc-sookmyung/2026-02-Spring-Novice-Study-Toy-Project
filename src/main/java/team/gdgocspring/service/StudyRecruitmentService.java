package team.gdgocspring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.Study;
import team.gdgocspring.repository.ApplicationRepository;
import team.gdgocspring.repository.StudyRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudyRecruitmentService {

    private final ApplicationRepository applicationRepository;
    private final StudyRepository studyRepository;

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

    // 스터디별 현재 참여 인원 조회
    @Transactional(readOnly = true)
    public Map<Long, Long> getParticipantCounts(List<Study> studies) {
        Map<Long, Long> counts = new LinkedHashMap<>();

        for (Study study : studies) {
            counts.put(study.getId(),
                    getCurrentParticipants(study.getId()));
        }

        return counts;
    }

    // 최종 참여자 목록 조회
    @Transactional(readOnly = true)
    public List<String> findParticipants(Long studyId, String userId) {

        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "존재하지 않는 스터디입니다."));

        if (!study.getLeader().getGoogleSubject().equals(userId)) {
            throw new AccessDeniedException(
                    "스터디장만 최종 참여자를 조회할 수 있습니다.");
        }

        List<String> participants = new ArrayList<>();

        participants.add(study.getLeader().getName());

        applicationRepository.findParticipants(
                studyId, ApplicationStatus.APPROVED
        ).forEach(application ->
                participants.add(application.getUser().getName()));

        return participants;
    }
}