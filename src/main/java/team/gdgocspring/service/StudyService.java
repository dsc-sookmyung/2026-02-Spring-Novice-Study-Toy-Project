
package team.gdgocspring.service;

import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.User;
import team.gdgocspring.dto.AddStudyRequest;
import team.gdgocspring.repository.StudyRepository;
import team.gdgocspring.repository.UserRepository;

import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudyService {

    private final StudyRepository studyRepository;
    private final UserRepository userRepository;

    public StudyService(StudyRepository studyRepository, UserRepository userRepository) {
        this.studyRepository = studyRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Study save(AddStudyRequest request, OidcUser account) {

        String leaderId = account.getSubject();

        User leader = userRepository.findById(leaderId)
                .orElseGet(() -> {
                    User newUser = new User(leaderId);
                    newUser.updateProfile(
                            account.getEmail(),
                            account.getFullName()
                    );
                    return userRepository.save(newUser);
                });

        Study study = request.toEntity(leader);

        return studyRepository.save(study);
    }

    public List<Study> findAll() {
        return studyRepository.findAll();
    }

    // 스터디 검색, 모집 상태 필터링 및 정렬
    @Transactional(readOnly = true)
    public List<Study> searchStudies(String keyword, String status, String sort) {

        keyword = keyword == null ? "" : keyword.trim();
        status = status == null ? "" : status.trim();

        Sort sorting;

        if ("oldest".equals(sort)) {
            sorting = Sort.by(Sort.Direction.ASC, "createdAt");
        } else {
            sorting = Sort.by(Sort.Direction.DESC, "createdAt");
        }

        return studyRepository.searchStudies(keyword, status, sorting);
    }
}
