package team.gdgocspring.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "study_bookmarks",
        uniqueConstraints = @UniqueConstraint(columnNames = {"study_id", "user_id"})
)

public class StudyBookmark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer bookmarkId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "study_id", nullable = false)
    private Study study;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected StudyBookmark() {}

    public StudyBookmark(Study study, User user) {
        this.study = study;
        this.user = user;
        this.createdAt = LocalDateTime.now();
    }

    public Integer getBookmarkId() { return bookmarkId; }
    public Study getStudy() { return study; }
    public User getUser() { return user; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}