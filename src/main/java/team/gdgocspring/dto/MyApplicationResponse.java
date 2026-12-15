package team.gdgocspring.dto;

import lombok.Getter;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.StudyApplication;

import java.time.LocalDateTime;

@Getter
public class MyApplicationResponse {

    private final String title;
    private final LocalDateTime createdAt;
    private final ApplicationStatus status;

    public MyApplicationResponse(StudyApplication application){
        this.title = application.getStudy().getTitle();
        this.createdAt = application.getCreatedAt();
        this.status = application.getStatus();
    }
}
