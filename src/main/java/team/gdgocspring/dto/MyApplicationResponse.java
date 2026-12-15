package team.gdgocspring.dto;

import lombok.Getter;
import team.gdgocspring.domain.Application;
import team.gdgocspring.domain.ApplicationStatus;

import java.time.LocalDateTime;

@Getter
public class MyApplicationResponse {

    private final String title;
    private final LocalDateTime createdAt;
    private final ApplicationStatus status;

    public MyApplicationResponse(Application application, String title){
        this.title = title;
        this.createdAt = application.getCreatedAt();
        this.status = application.getStatus();
    }
}
