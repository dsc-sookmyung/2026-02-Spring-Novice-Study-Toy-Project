package team.gdgocspring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import team.gdgocspring.domain.Application;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.User;

import team.gdgocspring.repository.ApplicationRepository;
import team.gdgocspring.repository.StudyRepository;
import team.gdgocspring.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudyRepository studyRepository;
    private final UserRepository userRepository;

    // 스터디 참가 신청
    @Transactional
    public void apply(Long studyId, String userId) {

        // 1. 로그인 사용자 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        // 2. 신청할 스터디 조회
        Study study = studyRepository.findById(studyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("스터디를 찾을 수 없습니다."));

        // 3. 본인이 개설한 스터디인지 확인
        if (study.getLeader().getGoogleSubject().equals(userId)) {
            throw new IllegalStateException(
                    "본인이 개설한 스터디에는 신청할 수 없습니다.");
        }

        // 4. 모집 중인지 확인
        if (!"OPEN".equals(study.getRecruitmentStatus())) {
            throw new IllegalStateException(
                    "모집이 종료된 스터디입니다.");
        }

        // 5. 기존 신청 내역 확인
        Application existing = applicationRepository
                .findByUserAndStudy(user, study)
                .orElse(null);

        if (existing != null) {

            if (existing.getStatus() == ApplicationStatus.CANCELED) {
                // 취소했던 신청은 다시 대기 상태로 변경
                existing.changeStatus(ApplicationStatus.PENDING);
                return;
            }

            throw new IllegalStateException(
                    "이미 신청한 이력이 있는 스터디입니다.");
        }

        // 6. 신규 신청 저장
        Application application = Application.builder()
                .user(user)
                .study(study)
                .build();

        applicationRepository.save(application);
    }

    // 스터디 참가 신청 취소
    @Transactional
    public void cancel(Long applicationId, String userId) {

        // 1. 신청 내역 조회
        Application application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("신청 내역을 찾을 수 없습니다."));

        // 2. 본인의 신청인지 확인
        if (!application.getUser().getGoogleSubject().equals(userId)) {
            throw new IllegalStateException(
                    "본인의 신청만 취소할 수 있습니다.");
        }

        // 3. 대기 중인 신청만 취소 가능
        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException(
                    "대기 중인 신청만 취소할 수 있습니다.");
        }

        // 4. 신청 상태 변경
        application.changeStatus(ApplicationStatus.CANCELED);
    }
    // 스터디 조회
    @Transactional(readOnly = true)
    public Application getMyApplication(Long studyId, String userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        Study study = studyRepository.findById(studyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("스터디를 찾을 수 없습니다."));

        return applicationRepository
                .findByUserAndStudy(user, study)
                .orElse(null);
    }
}