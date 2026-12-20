package team.gdgocspring.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@Table(
        name = "applications",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"user_id", "study_id"}
                )
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "study_id", nullable = false)
    private Study study;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ApplicationStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public StudyApplication(User user, Study study) {
        this.user = user;
        this.study = study;
        this.status = ApplicationStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public void cancel() {
        if (this.status != ApplicationStatus.PENDING) {
            throw new IllegalStateException(
                    "대기 중인 신청만 취소할 수 있습니다.");
        }

        this.status = ApplicationStatus.CANCELLED;
    }

    public void reapply() {
        if (this.status != ApplicationStatus.CANCELLED) {
            throw new IllegalStateException(
                    "취소한 신청만 다시 신청할 수 있습니다.");
        }

        this.status = ApplicationStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public void approve() {

        if (this.status != ApplicationStatus.PENDING) {
            throw new IllegalStateException(
                    "대기 중인 신청만 승인할 수 있습니다.");
        }

        this.status = ApplicationStatus.APPROVED;
    }

    public void reject() {

        if (this.status != ApplicationStatus.PENDING) {
            throw new IllegalStateException(
                    "대기 중인 신청만 거절할 수 있습니다.");
        }

        this.status = ApplicationStatus.REJECTED;
    }
}