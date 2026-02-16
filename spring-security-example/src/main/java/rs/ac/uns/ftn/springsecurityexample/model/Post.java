package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "post_tags", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();

    @Column(nullable = false)
    private String thumbnailPath;

    @Column
    private String compressedThumbnailPath;

    @Column(nullable = false)
    private boolean thumbnailCompressed = false;

    @Column
    private LocalDateTime thumbnailCompressedAt;

    @Column(nullable = false)
    private String videoPath;

    @Column
    private String transcodedVideoPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TranscodingStatus transcodingStatus = TranscodingStatus.PENDING;

    public enum TranscodingStatus { PENDING, PROCESSING, DONE, FAILED }

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private String location;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Long videoSize;

    @Column(nullable = false)
    private Long thumbnailSize;

    @Column(nullable = false)
    private Long viewCount = 0L;

    //Koje je zakazano vreme za obavljivanje posta
    private LocalDateTime scheduledAt;

    // Kada je post postao dostupan
    private LocalDateTime publishedAt;

    // Trajanje videa u sekundama
    private Long durationSeconds;

    public Post() {
        this.createdAt = LocalDateTime.now();
        this.tags = new HashSet<>();
        this.viewCount = 0L;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }

    public String getThumbnailPath() {
        return thumbnailPath;
    }

    public void setThumbnailPath(String thumbnailPath) {
        this.thumbnailPath = thumbnailPath;
    }

    public String getVideoPath() {
        return videoPath;
    }

    public void setVideoPath(String videoPath) {
        this.videoPath = videoPath;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Long getVideoSize() {
        return videoSize;
    }

    public void setVideoSize(Long videoSize) {
        this.videoSize = videoSize;
    }

    public Long getThumbnailSize() {
        return thumbnailSize;
    }

    public void setThumbnailSize(Long thumbnailSize) {
        this.thumbnailSize = thumbnailSize;
    }

    public Long getViewCount() {
        return viewCount;
    }

    public void setViewCount(Long viewCount) {
        this.viewCount = viewCount;
    }

    public String getTranscodedVideoPath() { return transcodedVideoPath; }
    public void setTranscodedVideoPath(String transcodedVideoPath) { this.transcodedVideoPath = transcodedVideoPath; }

    public TranscodingStatus getTranscodingStatus() { return transcodingStatus; }
    public void setTranscodingStatus(TranscodingStatus transcodingStatus) { this.transcodingStatus = transcodingStatus; }

    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

    public Long getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Long durationSeconds) { this.durationSeconds = durationSeconds; }

    public String getCompressedThumbnailPath() {
        return compressedThumbnailPath;
    }

    public void setCompressedThumbnailPath(String compressedThumbnailPath) {
        this.compressedThumbnailPath = compressedThumbnailPath;
    }

    public boolean isThumbnailCompressed() {
        return thumbnailCompressed;
    }

    public void setThumbnailCompressed(boolean thumbnailCompressed) {
        this.thumbnailCompressed = thumbnailCompressed;
    }

    public LocalDateTime getThumbnailCompressedAt() {
        return thumbnailCompressedAt;
    }

    public void setThumbnailCompressedAt(LocalDateTime thumbnailCompressedAt) {
        this.thumbnailCompressedAt = thumbnailCompressedAt;
    }
}

