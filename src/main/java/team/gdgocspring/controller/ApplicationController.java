package team.gdgocspring.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import team.gdgocspring.service.ApplicationService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    // 스터디 참가 신청
    @PostMapping("/studies/{studyId}")
    public ResponseEntity<String> apply(
            @PathVariable Long studyId,
            @AuthenticationPrincipal OidcUser account) {

        if (account == null) {
            return ResponseEntity.status(401).build();
        }

        try {
            applicationService.apply(studyId, account.getSubject());
            return ResponseEntity.status(201).build();

        } catch (IllegalStateException e) {
            return ResponseEntity.status(409).body(e.getMessage());
        }
    }
    // 스터디 참가 신청 취소
    @PostMapping("/{applicationId}/cancel")
    public ResponseEntity<Void> cancel(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal OidcUser account) {

        if (account == null) {
            return ResponseEntity.status(401).build();
        }

        applicationService.cancel(applicationId, account.getSubject());

        return ResponseEntity.noContent().build();
    }

    // 스터디 조회
    @GetMapping("/studies/{studyId}/me")
    public ResponseEntity<?> getMyApplication(
            @PathVariable Long studyId,
            @AuthenticationPrincipal OidcUser account) {

        if (account == null) {
            return ResponseEntity.status(401).build();
        }

        var application = applicationService.getMyApplication(
                studyId, account.getSubject());

        if (application == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(
                java.util.Map.of(
                        "applicationId", application.getId(),
                        "status", application.getStatus().name()
                )
        );
    }
}