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
    public ResponseEntity<Void> apply(
            @PathVariable Long studyId,
            @AuthenticationPrincipal OidcUser account) {

        if (account == null) {
            return ResponseEntity.status(401).build();
        }

        applicationService.apply(studyId, account.getSubject());

        return ResponseEntity.status(201).build();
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
}