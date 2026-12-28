package team.gdgocspring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.StudyApplication;
import team.gdgocspring.domain.User;
import team.gdgocspring.dto.ApplicantResponse;
import team.gdgocspring.dto.ParticipantResponse;
import team.gdgocspring.repository.StudyApplicationRepository;
import team.gdgocspring.repository.StudyRepository;
import team.gdgocspring.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudyApplicationService {

    private final StudyApplicationRepository applicationRepository;
    private final StudyRepository studyRepository;
    private final UserRepository userRepository;

    @Transactional
    public void apply(Long studyId, String googleSubject) {

        Study study = studyRepository.findByIdForUpdate(studyId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "존재하지 않는 스터디입니다."));

        User user = userRepository.findById(googleSubject)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "존재하지 않는 사용자입니다."));

        if (study.getLeaderId().equals(googleSubject)) {
            throw new IllegalStateException(
                    "자신이 개설한 스터디에는 신청할 수 없습니다.");
        }

        if (study.isClose()) {
            throw new IllegalStateException(
                    "모집이 마감된 스터디입니다.");
        }

        long currentCount = getCurrentCount(studyId);

        if (currentCount >= study.getCapacity()) {
            throw new IllegalStateException(
                    "모집 정원이 가득 찼습니다.");
        }

        Optional<StudyApplication> existingApplication =
                applicationRepository
                        .findByStudy_IdAndUser_GoogleSubject(
                                studyId, googleSubject);

        if (existingApplication.isPresent()) {

            StudyApplication application =
                    existingApplication.get();

            switch (application.getStatus()) {

                case PENDING:
                    throw new IllegalStateException(
                            "이미 신청한 스터디입니다.");

                case APPROVED:
                    throw new IllegalStateException(
                            "이미 참여 중인 스터디입니다.");

                case REJECTED:
                    throw new IllegalStateException(
                            "거절된 스터디에는 재신청할 수 없습니다.");

                case CANCELLED:
                    application.reapply();
                    return;
            }
        }

        StudyApplication application =
                new StudyApplication(user, study);

        applicationRepository.save(application);
    }

    @Transactional
    public void cancel(Long studyId, String googleSubject) {

        studyRepository.findByIdForUpdate(studyId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "존재하지 않는 스터디입니다."));

        StudyApplication application = applicationRepository
                .findByStudy_IdAndUser_GoogleSubject(
                        studyId, googleSubject)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "신청 내역이 존재하지 않습니다."));

        application.cancel();
    }


    @Transactional(readOnly = true)
    public ApplicationStatus getApplicationStatus(
            Long studyId, String googleSubject) {

        return applicationRepository
                .findByStudy_IdAndUser_GoogleSubject(
                        studyId, googleSubject)
                .map(StudyApplication::getStatus)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public long getCurrentCount(Long studyId) {

        long approvedCount = applicationRepository
                .countByStudy_IdAndStatus(
                        studyId, ApplicationStatus.APPROVED);

        return approvedCount + 1;
    }

    // 스터디장 권한 검증
    private void validateLeader(
            Study study, String googleSubject) {
        if (!study.getLeaderId().equals(googleSubject)) {
            throw new AccessDeniedException("스터디장만 신청자를 관리할 수 있습니다.");
        }
    }

    // 스터디별 참가 신청자 목록 조회
    @Transactional(readOnly = true)
    public List<ApplicantResponse> getApplicants(
            Long studyId, String googleSubject, ApplicationStatus status) {

        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 스터디입니다."));

        validateLeader(study, googleSubject);

        List<StudyApplication> applications;

        if (status == null) {
            applications = applicationRepository.findAllByStudy_IdOrderByCreatedAtAsc(studyId);
        } else {
            applications = applicationRepository.findAllByStudy_IdAndStatusOrderByCreatedAtAsc(studyId, status);
        }

        return applications
                .stream()
                .map(ApplicantResponse::new)
                .toList();
    }

    // 스터디별 최종 참여자 목록 조회
    @Transactional(readOnly = true)
    public List<ParticipantResponse> getParticipants(
            Long studyId, String googleSubject) {
        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 스터디입니다."));

        validateLeader(study, googleSubject);

        if (!study.isClose()) {
            throw new IllegalStateException("아직 모집이 완료되지 않았습니다. 모집 완료 후 최종 참여자가 확정됩니다.");
        }

        // 스터디장 조회 : 신청 내역에 없으므로 따로 조회
        User leader = userRepository.findById(study.getLeaderId())
                .orElseThrow(() -> new IllegalArgumentException("스터디장을 찾을 수 없습니다."));

        List<ParticipantResponse> participants = new ArrayList<>();

        participants.add(new ParticipantResponse(leader, true));

        List<StudyApplication> applications = applicationRepository
                .findAllByStudy_IdAndStatusOrderByCreatedAtAsc(studyId, ApplicationStatus.APPROVED);

        for (StudyApplication application : applications) {
            participants.add(new ParticipantResponse(application.getUser(), false));
        }

        return participants;
    }

    // 특정 스터디의 특정 신청 내역 조회
    private StudyApplication findApplication(
            Long studyId, Long applicationId) {

        return applicationRepository
                .findByIdAndStudy_Id(applicationId, studyId)
                .orElseThrow(() -> new IllegalArgumentException("해당 스터디의 신청 내역이 없습니다."));
    }

    // 참가 신청 승인
    @Transactional
    public void approve(
            Long studyId,
            Long applicationId,
            String googleSubject) {

        Study study = studyRepository.findByIdForUpdate(studyId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 스터디입니다."));

        validateLeader(study, googleSubject);

        StudyApplication application = findApplication(studyId, applicationId);

        long currentCount = getCurrentCount(studyId);

        if (currentCount >= study.getCapacity()) {
            throw new IllegalStateException("모집 정원이 가득 차 승인할 수 없습니다.");
        }

        application.approve();

        if (currentCount + 1 == study.getCapacity()) {
            study.updateClose(true);
        }
    }

    // 참가 신청 거절
    @Transactional
    public void reject(
            Long studyId,
            Long applicationId,
            String googleSubject) {

        Study study = studyRepository.findByIdForUpdate(studyId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 스터디입니다."));

        validateLeader(study, googleSubject);

        StudyApplication application = findApplication(studyId, applicationId);

        application.reject();
    }
}