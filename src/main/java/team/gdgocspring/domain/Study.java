package team.gdgocspring.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.util.ArrayList;
import java.util.List;

import java.time.LocalDateTime;

@Entity
@Table(name = "studies")
public class Study {
    @Id
    @Column(name = "study_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer studyId;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;
    private int capacity;

    @Column(name = "is_closed", nullable = false)
    private boolean isClosed;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @OneToMany(mappedBy = "study", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<StudyApplication> applications = new ArrayList<>();

    public User getOwner() {
        return owner;
    }
    public Integer getStudyId() {
        return studyId;
    }
    public String getTitle() {
        return title;
    }
    public String getDescription() {
        return description;
    }
    public int getCapacity() {
        return capacity;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public boolean isClosed() {
        return isClosed;
    }

    protected Study() {
    }

    public Study(String title, String description, int capacity, User owner) {
        this.title = title;
        this.description = description;
        this.capacity = capacity;
        this.owner = owner;
    }

    public void update(String title, String description, int capacity, int currentParticipantCount) {
        if (capacity < currentParticipantCount) {
            throw new IllegalArgumentException("모집 정원은 현재 참여 인원(" + currentParticipantCount + "명)보다 적게 설정할 수 없습니다.");
        }
        this.title = title;
        this.description = description;
        this.capacity = capacity;
    }
    //모집 (수동)마감
    public void close() {
        this.isClosed = true;
    }
    //모집 마감된 스터디 재오픈
    public void reopen(int currentParticipantCount) {
        if (currentParticipantCount >= this.capacity) {
            throw new IllegalStateException("현재 참여 인원이 정원에 도달하여 모집을 재오픈할 수 없습니다. 정원을 먼저 늘려주세요.");
        }
        this.isClosed = false;
    }
    //자동 마감
    public void syncClosedStatus(int currentParticipantCount) {
        if (currentParticipantCount >= this.capacity) {
            this.isClosed = true;
        }
    }

}
