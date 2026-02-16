package rs.ac.uns.ftn.springsecurityexample.dto;

import rs.ac.uns.ftn.springsecurityexample.model.Post;
import java.time.LocalDateTime;
import java.util.Set;

public class PostResponse {

    private Long id;
    private String title;
    private String description;
    private Set<String> tags;
    private LocalDateTime createdAt;
    private String location;
    private Long userId;
    private String username;
    private Long videoSize;
    private Long thumbnailSize;
    private Long viewCount;

    private Long likeCount;
    private boolean likedByMe;


    private LocalDateTime scheduledAt;
    private LocalDateTime publishedAt;
    private Long durationSeconds;

    private String transcodedVideoPath;
    private String transcodingStatus;


    public PostResponse() {
    }

    public PostResponse(Post post) {
        this.id = post.getId();
        this.title = post.getTitle();
        this.description = post.getDescription();
        this.tags = post.getTags();
        this.createdAt = post.getCreatedAt();
        this.location = post.getLocation();
        this.userId = post.getUser().getId();
        this.username = post.getUser().getUsername();
        this.videoSize = post.getVideoSize();
        this.thumbnailSize = post.getThumbnailSize();
        this.viewCount = post.getViewCount();

        this.scheduledAt = post.getScheduledAt();
        this.publishedAt = post.getPublishedAt();
        this.durationSeconds = post.getDurationSeconds();

        this.likeCount = 0L;
        this.likedByMe = false;

        this.transcodedVideoPath = post.getTranscodedVideoPath();
        this.transcodingStatus = post.getTranscodingStatus() != null ? post.getTranscodingStatus().name() : null;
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public Long getLikeCount() { return likeCount; }
    public void setLikeCount(Long likeCount) { this.likeCount = likeCount; }

    public boolean isLikedByMe() { return likedByMe; }
    public void setLikedByMe(boolean likedByMe) { this.likedByMe = likedByMe; }


    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

    public Long getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Long durationSeconds) { this.durationSeconds = durationSeconds; }


    public String getTranscodedVideoPath() { return transcodedVideoPath; }
    public void setTranscodedVideoPath(String transcodedVideoPath) { this.transcodedVideoPath = transcodedVideoPath; }

    public String getTranscodingStatus() { return transcodingStatus; }
    public void setTranscodingStatus(String transcodingStatus) { this.transcodingStatus = transcodingStatus; }

}

