package team.gdgocspring.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.StudyBookmark;
import team.gdgocspring.domain.User;
import team.gdgocspring.repository.StudyBookmarkRepository;

import java.util.List;
import java.util.Optional;

@Service
public class StudyBookmarkService {

    private final StudyBookmarkRepository bookmarks;
    private final StudyService studyService;

    public StudyBookmarkService(StudyBookmarkRepository bookmarks, StudyService studyService) {
        this.bookmarks = bookmarks;
        this.studyService = studyService;
    }

    @Transactional
    public boolean toggleBookmark(Integer studyId, User user) {
        Study study = studyService.getStudy(studyId);
        Optional<StudyBookmark> existing = bookmarks.findByStudyAndUser(study, user);

        if (existing.isPresent()) {
            bookmarks.delete(existing.get());
            return false; // 찜 취소됨
        }
        bookmarks.save(new StudyBookmark(study, user));
        return true; // 찜 완료됨
    }

    @Transactional(readOnly = true)
    public boolean isBookmarked(Study study, User user) {
        return bookmarks.existsByStudyAndUser(study, user);
    }

    @Transactional(readOnly = true)
    public List<StudyBookmark> getMyBookmarks(User user) {
        return bookmarks.findByUserOrderByCreatedAtDesc(user);
    }
}