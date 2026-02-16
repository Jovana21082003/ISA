package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "popular_videos_run")
public class PopularVideosRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime runAt;

    @PrePersist
    public void prePersist() {
        if (runAt == null) runAt = LocalDateTime.now();
    }

    public PopularVideosRun() {}

    public PopularVideosRun(LocalDateTime runAt) {
        this.runAt = runAt;
    }

    public Long getId() { return id; }
    public LocalDateTime getRunAt() { return runAt; }
}