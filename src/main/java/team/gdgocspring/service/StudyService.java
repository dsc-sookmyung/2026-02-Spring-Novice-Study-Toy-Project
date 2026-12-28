package team.gdgocspring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.StudyApplication;
import team.gdgocspring.domain.User;
import team.gdgocspring.dto.AddStudyRequest;
import team.gdgocspring.dto.MyApplicationResponse;
import team.gdgocspring.dto.UpdateStudyRequest;
import team.gdgocspring.repository.StudyRepository;
import team.gdgocspring.repository.UserRepository;
import team.gdgocspring.repository.StudyApplicationRepository;
import java.util.List;

@RequiredArgsConstructor
@Service
public class StudyService {

    private final StudyRepository studyRepository;
    private final UserRepository userRepository;
    private final StudyApplicationRepository applicationRepository;

    @Transactional
    public Study save(AddStudyRequest request, String googleSubject) {
        User user = userRepository.findById(googleSubject)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("제목을 입력해 주세요.");
        }
        if (request.getDescription() == null || request.getDescription().isBlank()) {
            throw new IllegalArgumentException("스터디 소개를 입력해 주세요.");
        }
        if (request.getCapacity() == null || request.getCapacity() < 2) {
            throw new IllegalArgumentException("모집 정원은 스터디장을 포함해 2명 이상이어야 합니다.");
        }

        return studyRepository.save(request.toEntity(user.getGoogleSubject()));
    }

    // DB에 저장되어 있는 스터디 모집글을 모두 가져오는 메서드
    // study 테이블에 저장된 모든 테이블 조회
    public List<Study> findAll() {
        return studyRepository.findAll();
    }

    public List<Study> search(String keyword, String status) {
        boolean hasKeyword = keyword != null && !keyword.isBlank();

        Boolean close = null;
        if ("open".equals(status)) {
            close = false;
        } else if ("closed".equals(status)) {
            close = true;
        }

        if (hasKeyword && close != null) {
            return studyRepository.findByTitleContainingAndClose(keyword.trim(), close);
        }
        if (hasKeyword) {
            return studyRepository.findByTitleContaining(keyword.trim());
        }
        if (close != null ) {
            return studyRepository.findByClose(close);
        }
        return studyRepository.findAll();
    }

    // DB에 저장되어 있는 스터디 모집글의 ID를 이용하여 글을 조회하는 메서드
    public Study findById(long id) {
        return studyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 스터디입니다. : " + id));
    }

    @Transactional
    public void delete(long id, String googleSubject) {

        Study study = studyRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "존재하지 않는 스터디입니다."));

        if (!study.getLeaderId().equals(googleSubject)) {
            throw new IllegalArgumentException(
                    "스터디 개설자만 삭제할 수 있습니다.");
        }

        applicationRepository.deleteByStudy_Id(id);

        studyRepository.delete(study);
    }

    @Transactional
    public Study update(long id, UpdateStudyRequest request, String googleSubject) {
        Study study = studyRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "존재하지 않는 스터디입니다."));

        if (!study.getLeaderId().equals(googleSubject)) {
            throw new IllegalArgumentException(
                    "스터디 개설자만 수정할 수 있습니다.");
        }

        String title = request.getTitle();
        String description = request.getDescription();
        Integer capacity = request.getCapacity();

        if (title == null || title.isBlank() || description == null || description.isBlank()) {
            throw new IllegalArgumentException("제목과 스터디 소개를 입력해 주세요.");
        }
        if (capacity == null || capacity < 2) {
            throw new IllegalArgumentException(
                    "모집 정원은 스터디장을 포함해 2명 이상이어야 합니다.");
        }

        long currentCount = applicationRepository.countByStudy_IdAndStatus(id, ApplicationStatus.APPROVED) + 1;

        if (capacity < currentCount) {
            throw new IllegalArgumentException("모집 정원은 현재 인원보다 적게 설정할 수 없습니다.");
        }

        study.update(title, description, capacity);
        study.updateClose(capacity == currentCount);
        return study;
    }

    @Transactional(readOnly = true)
    public Study findForEdit(long id, String googleSubject) {
        Study study = findById(id);

        if (!study.getLeaderId().equals(googleSubject)) {
            throw new IllegalArgumentException(
                    "스터디 개설자만 수정할 수 있습니다.");
        }

        return study;
    }

    // 내가 개설한 스터디 조회
    @Transactional(readOnly = true)
    public List<Study> findMyStudies(String leaderId) {
        return studyRepository.findByLeaderId(leaderId);
    }

    // 내 신청 내역 조회
    @Transactional(readOnly = true)
    public List<MyApplicationResponse> findMyApplications(String googleSubject) {
        return applicationRepository.findByUser_GoogleSubjectOrderByCreatedAtDesc(googleSubject).stream()
                .map(MyApplicationResponse::new)
                .toList();
    }
}