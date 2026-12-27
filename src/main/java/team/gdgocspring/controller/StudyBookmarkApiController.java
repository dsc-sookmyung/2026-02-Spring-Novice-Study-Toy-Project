package team.gdgocspring.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import team.gdgocspring.domain.User;
import team.gdgocspring.service.StudyBookmarkService;
import team.gdgocspring.service.UserService;

import java.util.Map;

@RestController
@RequestMapping("/api/studies")
public class StudyBookmarkApiController {

    private final StudyBookmarkService bookmarkService;
    private final UserService userService;

    public StudyBookmarkApiController(StudyBookmarkService bookmarkService, UserService userService) {
        this.bookmarkService = bookmarkService;
        this.userService = userService;
    }

    @PostMapping("/{studyId}/bookmark")
    public ResponseEntity<Map<String, Boolean>> toggleBookmark(@PathVariable Integer studyId, @AuthenticationPrincipal OidcUser account) {
        if (account == null) {
            return ResponseEntity.status(401).build();
        }
        User currentUser = userService.getUser(account.getSubject());
        boolean bookmarked = bookmarkService.toggleBookmark(studyId, currentUser);
        return ResponseEntity.ok(Map.of("bookmarked", bookmarked));
    }
}