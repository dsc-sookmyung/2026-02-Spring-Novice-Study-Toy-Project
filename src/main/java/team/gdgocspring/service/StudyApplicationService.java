package team.gdgocspring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.StudyApplication;
import team.gdgocspring.domain.User;
import team.gdgocspring.repository.StudyApplicationRepository;
import team.gdgocspring.repository.StudyRepository;
import team.gdgocspring.repository.UserRepository;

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
}