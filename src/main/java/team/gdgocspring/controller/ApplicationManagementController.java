package team.gdgocspring.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import team.gdgocspring.domain.Application;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.service.ApplicationManagementService;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/studies/{studyId}/applicants")
public class ApplicationManagementController {

    private final ApplicationManagementService applicationManagementService;

    // 1. 스터디별 신청자 목록 조회 및 상태별 필터링
    @GetMapping
    public ResponseEntity<?> getApplicants(
            @PathVariable Long studyId,
            @RequestParam(required = false) ApplicationStatus status,
            @AuthenticationPrincipal OidcUser account) {

        if (account == null) {
            return ResponseEntity.status(401).build();
        }

        try {
            List<Application> applicants;

            if (status == null) {
                applicants = applicationManagementService.getApplicants(
                        studyId, account.getSubject());
            } else {
                applicants = applicationManagementService.getApplicantsByStatus(
                        studyId, status, account.getSubject());
            }

            List<Map<String, Object>> response = applicants.stream()
                    .map(application -> Map.<String, Object>of(
                            "applicationId", application.getId(),
                            "userName", application.getUser().getName(),
                            "status", application.getStatus().name(),
                            "createdAt", application.getCreatedAt()
                    ))
                    .toList();

            return ResponseEntity.ok(response);

        } catch (AccessDeniedException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 2. 신청 승인
    @PatchMapping("/{applicationId}/approve")
    public ResponseEntity<String> approve(
            @PathVariable Long studyId,
            @PathVariable Long applicationId,
            @AuthenticationPrincipal OidcUser account) {

        if (account == null) {
            return ResponseEntity.status(401).build();
        }

        try {
            applicationManagementService.approve(
                    studyId, applicationId, account.getSubject());

            return ResponseEntity.noContent().build();

        } catch (AccessDeniedException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(409).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 3. 신청 거절
    @PatchMapping("/{applicationId}/reject")
    public ResponseEntity<String> reject(
            @PathVariable Long studyId,
            @PathVariable Long applicationId,
            @AuthenticationPrincipal OidcUser account) {

        if (account == null) {
            return ResponseEntity.status(401).build();
        }

        try {
            applicationManagementService.reject(
                    studyId, applicationId, account.getSubject());

            return ResponseEntity.noContent().build();

        } catch (AccessDeniedException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(409).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}