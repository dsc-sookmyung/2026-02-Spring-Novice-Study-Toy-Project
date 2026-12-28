package team.gdgocspring.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.dto.ApplicantResponse;
import team.gdgocspring.dto.ParticipantResponse;
import team.gdgocspring.service.StudyApplicationService;
import java.security.Principal;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class StudyApplicationApiController {

    private final StudyApplicationService applicationService;

    @PostMapping("/api/studies/{id}/applications")
    public ResponseEntity<Void> apply(
            @PathVariable("id") Long id,
            Principal principal) {

        applicationService.apply(id, principal.getName());

        return ResponseEntity.status(HttpStatus.CREATED)
                .build();
    }

    @DeleteMapping("/api/studies/{id}/applications")
    public ResponseEntity<Void> cancel(
            @PathVariable("id") Long id,
            Principal principal) {

        applicationService.cancel(id, principal.getName());

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleNotFound(
            IllegalArgumentException e) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleConflict(
            IllegalStateException e) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    // 스터디별 신청자 목록 조회
    @GetMapping("/api/studies/{studyId}/applications")
    public ResponseEntity<List<ApplicantResponse>> getApplicants(
            @PathVariable("studyId") Long studyId,
            Principal principal,
            @RequestParam(value = "status", required = false) ApplicationStatus status ) {

        List<ApplicantResponse> applicants =
                applicationService.getApplicants(
                        studyId, principal.getName(), status);

        return ResponseEntity.ok(applicants);
    }

    // 스터디별 참여자 목록 조회
    @GetMapping("/api/studies/{studyId}/participants")
    public ResponseEntity<List<ParticipantResponse>> getParticipants(
            @PathVariable("studyId") Long studyId,
            Principal principal ) {
        List<ParticipantResponse> participants =
                applicationService.getParticipants(
                        studyId, principal.getName());

        return ResponseEntity.ok(participants);
    }

    // 참가 신청 승인
    @PatchMapping(
            "/api/studies/{studyId}/applications/{applicationId}/approve")
    public ResponseEntity<Void> approve(
            @PathVariable("studyId") Long studyId,
            @PathVariable("applicationId") Long applicationId,
            Principal principal) {

        applicationService.approve(
                studyId,
                applicationId,
                principal.getName());

        return ResponseEntity.noContent().build();
    }

    // 참가 신청 거절
    @PatchMapping(
            "/api/studies/{studyId}/applications/{applicationId}/reject")
    public ResponseEntity<Void> reject(
            @PathVariable("studyId") Long studyId,
            @PathVariable("applicationId") Long applicationId,
            Principal principal) {

        applicationService.reject(
                studyId,
                applicationId,
                principal.getName());

        return ResponseEntity.noContent().build();
    }

    // 스터디장 권한 예외 처리
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> handleAccessDenied(
            AccessDeniedException e) {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(e.getMessage());
    }
}