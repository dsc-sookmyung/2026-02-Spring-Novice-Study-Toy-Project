package team.gdgocspring.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.StudyApplication;
import team.gdgocspring.domain.User;
import team.gdgocspring.repository.StudyApplicationRepository;
import team.gdgocspring.repository.StudyRepository;

import java.util.List;
import java.util.Optional;

@Service
public class StudyApplicationService {

    private final StudyApplicationRepository applications;
    private final StudyRepository studies;

    public StudyApplicationService(StudyApplicationRepository applications, StudyRepository studies) {
        this.applications = applications;
        this.studies = studies;
    }

    // 1. 스터디 참가 신청
    @Transactional
    public StudyApplication apply(Integer studyId, User applicant) {
        Study study = studies.findById(studyId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 스터디입니다."));

        // 규칙 1: 스터디장 본인 신청 불가
        if (study.getOwner().getGoogleSubject().equals(applicant.getGoogleSubject())) {
            throw new IllegalArgumentException("본인이 개설한 스터디에는 참가 신청할 수 없습니다.");
        }

        // 규칙 2: 모집 마감된 스터디 신청 불가
        if (study.isClosed()) {
            throw new IllegalStateException("모집이 마감된 스터디입니다.");
        }

        // 규칙 3: 기존 신청 내역 확인
        Optional<StudyApplication> existingOpt = applications.findByStudyAndApplicant(study, applicant);
        if (existingOpt.isPresent()) {
            StudyApplication existing = existingOpt.get();

            // 취소(CANCELED) 상태라면 새 행을 만들지 않고 기존 행을 PENDING으로 재사용
            if (existing.getStatus() == ApplicationStatus.CANCELED) {
                existing.reapply();
                return existing;
            }

            // 대기(PENDING), 승인(APPROVED), 거절(REJECTED) 상태는 재신청 불가
            throw new IllegalStateException("이미 참가 신청했거나 거절된 스터디입니다.");
        }

        StudyApplication application = new StudyApplication(study, applicant);
        return applications.save(application);
    }

    // 2. 스터디 참가 신청 취소
    @Transactional
    public void cancel(Integer applicationId, User currentUser) {
        StudyApplication application = applications.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 신청 내역입니다."));

        // 규칙 1: 신청자 본인 확인
        if (!application.getApplicant().getGoogleSubject().equals(currentUser.getGoogleSubject())) {
            throw new IllegalArgumentException("본인의 참가 신청만 취소할 수 있습니다.");
        }

        // 규칙 2: 대기(PENDING) 상태일 때만 취소 가능 (StudyApplication.cancel() 내부 검증)
        application.cancel();
    }

    // 3. 본인의 참가 신청 내역 전체 조회 (마이페이지용)
    @Transactional(readOnly = true)
    public List<StudyApplication> getMyApplications(User applicant) {
        return applications.findByApplicantOrderByAppliedAtDesc(applicant);
    }

    // 4. 특정 스터디에 대한 본인의 현재 유효 신청(PENDING/APPROVED) 조회 (상세페이지 버튼 분기용)
    @Transactional(readOnly = true)
    public Optional<StudyApplication> getActiveApplication(Study study, User applicant) {
        return applications.findFirstByStudyAndApplicantAndStatusInOrderByAppliedAtDesc(
                study, applicant, List.of(ApplicationStatus.PENDING, ApplicationStatus.APPROVED, ApplicationStatus.REJECTED)
        );
    }
    
    @Transactional(readOnly = true)
    public List<StudyApplication> getApplications(
            Integer studyId, ApplicationStatus status, User currentUser
    ) {
        // 스터디 ID로 스터디 조회
        Study study = studies.findById(studyId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 스터디입니다."));

        // 스터디장 권한 검사
        if (!study.getOwner().getGoogleSubject().equals(currentUser.getGoogleSubject())) {
            throw new IllegalArgumentException("스터디장만 신청자 목록을 조회할 수 있습니다.");
        }

        // status가 null이면 전체 신청 내역 조회
        if (status == null) {
            return applications.findByStudyOrderByAppliedAtDesc(study);
        }
        // status가 지정되어 있으면 상태별 신청 내역 조회
        return applications.findByStudyAndStatusOrderByAppliedAtDesc(study, status);
    }

    @Transactional
    public Integer approve(Integer applicationId, User currentUser) {
        // 신청 내역 조회
        StudyApplication application = applications.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 신청 내역입니다."));

        // 비관적 락 -> 해당 스터디 행 잠금
        Study study = studies.findByIdForUpdate(application.getStudy().getStudyId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 스터디입니다."));

        // 스터디장 권한 검사
        if (!study.getOwner().getGoogleSubject().equals(currentUser.getGoogleSubject())) {
            throw new IllegalArgumentException("스터디장만 신청을 승인할 수 있습니다.");
        }

        // 현재 참여 인원 계산
        int approvedCount = applications.countByStudyAndStatus(study, ApplicationStatus.APPROVED);
        int currentParticipantCount = approvedCount + 1;

        // 이미 정원이 찼다면 예외 발생
        if (currentParticipantCount >= study.getCapacity()) {
            throw new IllegalStateException("모집 정원이 초과되었습니다.");
        }

        // 신청 승인
        application.approve();

        // 모집 상태 갱신
        study.syncClosedStatus(currentParticipantCount + 1);

        return study.getStudyId();
    }

    @Transactional
    public Integer reject(Integer applicationId, User currentUser) {
        // 신청 내역 조회
        StudyApplication application = applications.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 신청 내역입니다."));

        // 해당 스터디 객체 가져오기
        Study study = application.getStudy();

        // 스터디장 권한 검사
        if (!study.getOwner().getGoogleSubject().equals(currentUser.getGoogleSubject())) {
            throw new IllegalArgumentException("스터디장만 신청을 거절할 수 있습니다.");
        }

        // 신청 거절
        application.reject();

        return study.getStudyId();
    }
}