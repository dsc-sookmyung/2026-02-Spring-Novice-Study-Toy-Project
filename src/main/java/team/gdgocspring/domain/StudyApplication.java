package team.gdgocspring.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "study_applications")
public class StudyApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_id")
    private Integer applicationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "study_id", nullable = false)
    private Study study;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id", nullable = false)
    private User applicant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status;

    @Column(name = "applied_at", nullable = false)
    private LocalDateTime appliedAt;

    protected StudyApplication() {
    }

    public StudyApplication(Study study, User applicant) {
        this.study = study;
        this.applicant = applicant;
        this.status = ApplicationStatus.PENDING;
        this.appliedAt = LocalDateTime.now();
    }

    public void cancel() {
        if (this.status != ApplicationStatus.PENDING) {
            throw new IllegalStateException("대기 중인 신청만 취소할 수 있습니다.");
        }
        this.status = ApplicationStatus.CANCELED;
    }

    public void reapply() {
        if (this.status != ApplicationStatus.CANCELED) {
            throw new IllegalStateException("취소된 신청만 재신청할 수 있습니다.");
        }
        this.status = ApplicationStatus.PENDING;
        this.appliedAt = LocalDateTime.now();
    }

    public void approve() {
        // 대기 상태인지 검사
        if (this.status != ApplicationStatus.PENDING) {
            throw new IllegalStateException("대기 중인 신청만 승인할 수 있습니다.");
        }
        // 승인 상태로 변경
        this.status = ApplicationStatus.APPROVED;
    }

    public void reject() {
        // 대기 상태인지 검사
        if (this.status != ApplicationStatus.PENDING) {
            throw new IllegalStateException("대기 중인 신청만 거절할 수 있습니다.");
        }
        // 거절 상태로 변경
        this.status = ApplicationStatus.REJECTED;
    }

    public Integer getApplicationId() {
        return applicationId;
    }

    public Study getStudy() {
        return study;
    }

    public User getApplicant() {
        return applicant;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }
}