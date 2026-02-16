package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "post_view_event",
        indexes = {
                @Index(name = "idx_pve_viewed_at", columnList = "viewedAt"),
                @Index(name = "idx_pve_post_viewed_at", columnList = "post_id,viewedAt")
        })
public class PostViewEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @Column(nullable = false)
    private LocalDateTime viewedAt;

    @PrePersist
    public void prePersist() {
        if (viewedAt == null) viewedAt = LocalDateTime.now();
    }

    public PostViewEvent() {}

    public PostViewEvent(Post post, LocalDateTime viewedAt) {
        this.post = post;
        this.viewedAt = viewedAt;
    }

    public Long getId() { return id; }
    public Post getPost() { return post; }
    public LocalDateTime getViewedAt() { return viewedAt; }
}