package team.gdgocspring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import team.gdgocspring.domain.Application;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.Study;
import team.gdgocspring.repository.ApplicationRepository;
import team.gdgocspring.repository.StudyRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationManagementService {

    private final ApplicationRepository applicationRepository;
    private final StudyRepository studyRepository;
    private final StudyRecruitmentService studyRecruitmentService;

    // 1. 스터디별 신청자 목록 조회
    @Transactional(readOnly = true)
    public List<Application> getApplicants(Long studyId, String userId) {

        Study study = studyRepository.findById(studyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("스터디를 찾을 수 없습니다."));

        validateLeader(study, userId);

        return applicationRepository.findApplicantsByStudyId(studyId);
    }

    // 2. 신청 상태별 필터링
    @Transactional(readOnly = true)
    public List<Application> getApplicantsByStatus(
            Long studyId, ApplicationStatus status, String userId) {

        Study study = studyRepository.findById(studyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("스터디를 찾을 수 없습니다."));

        validateLeader(study, userId);

        return applicationRepository.findApplicantsByStudyIdAndStatus(
                studyId, status);
    }

    // 3. 신청 승인
    @Transactional
    public void approve(Long studyId, Long applicationId, String userId) {

        // 동일 스터디의 동시 승인 방지를 위한 잠금 조회
        Study study = studyRepository.findByIdForUpdate(studyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("스터디를 찾을 수 없습니다."));

        // 스터디장 권한 검증
        validateLeader(study, userId);

        // 신청 내역 조회
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("신청 내역을 찾을 수 없습니다."));

        // 해당 스터디의 신청인지 확인
        validateApplicationStudy(application, studyId);

        // PENDING 상태인지 확인
        validatePending(application);

        // 모집 중인지 확인
        if (!"OPEN".equals(study.getRecruitmentStatus())) {
            throw new IllegalStateException("모집이 종료된 스터디입니다.");
        }

        // 정원 초과 여부 확인
        studyRecruitmentService.validateApproval(study);

        // 승인 처리
        application.changeStatus(ApplicationStatus.APPROVED);

        // 승인 상태를 DB에 반영한 뒤 정원 재계산
        applicationRepository.flush();

        // 정원이 찼다면 모집 마감
        studyRecruitmentService.closeIfFull(study);
    }

    // 4. 신청 거절
    @Transactional
    public void reject(Long studyId, Long applicationId, String userId) {

        Study study = studyRepository.findById(studyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("스터디를 찾을 수 없습니다."));

        validateLeader(study, userId);

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("신청 내역을 찾을 수 없습니다."));

        validateApplicationStudy(application, studyId);
        validatePending(application);

        application.changeStatus(ApplicationStatus.REJECTED);
    }

    // 5. 스터디장 권한 확인
    private void validateLeader(Study study, String userId) {

        if (!study.getLeader().getGoogleSubject().equals(userId)) {
            throw new AccessDeniedException(
                    "스터디장만 신청자를 관리할 수 있습니다.");
        }
    }

    // 6. 신청 내역이 해당 스터디에 속하는지 확인
    private void validateApplicationStudy(
            Application application, Long studyId) {

        if (!application.getStudy().getId().equals(studyId)) {
            throw new IllegalArgumentException(
                    "해당 스터디의 신청 내역이 아닙니다.");
        }
    }

    // 7. 대기 중인 신청인지 확인
    private void validatePending(Application application) {

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException(
                    "대기 중인 신청만 처리할 수 있습니다.");
        }
    }
}