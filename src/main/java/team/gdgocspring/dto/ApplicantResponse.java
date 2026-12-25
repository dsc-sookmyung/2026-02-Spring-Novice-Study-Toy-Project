package team.gdgocspring.dto;

import lombok.Getter;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.StudyApplication;

import java.time.LocalDateTime;

@Getter
public class ApplicantResponse {

    private final Long applicationId;
    private final String name;
    private final LocalDateTime createdAt;
    private final ApplicationStatus status;

    public ApplicantResponse(StudyApplication application) {

        this.applicationId = application.getId();
        this.name = application.getUser().getName();
        this.createdAt = application.getCreatedAt();
        this.status = application.getStatus();
    }
}
