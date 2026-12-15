package team.gdgocspring.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.gdgocspring.service.StudyApplicationService;
import java.security.Principal;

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
}