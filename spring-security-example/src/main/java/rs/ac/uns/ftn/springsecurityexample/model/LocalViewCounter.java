package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.*;

/**
 * Local view counter for replica-specific view counting.
 * Each replica maintains its own local_view_counters table.
 */
@Entity
@Table(name = "local_view_counters")
public class LocalViewCounter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long postId;

    @Column(nullable = false)
    private Long viewCount = 0L;

    public LocalViewCounter() {
        this.viewCount = 0L;
    }

    public LocalViewCounter(Long postId) {
        this.postId = postId;
        this.viewCount = 0L;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public Long getViewCount() {
        return viewCount;
    }

    public void setViewCount(Long viewCount) {
        this.viewCount = viewCount;
    }

    public void incrementViewCount() {
        this.viewCount++;
    }
}

