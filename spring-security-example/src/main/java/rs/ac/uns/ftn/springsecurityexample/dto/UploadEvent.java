package rs.ac.uns.ftn.springsecurityexample.dto;

import java.time.LocalDateTime;

public class UploadEvent {
    private Long videoId;
    private String title;
    private String description;
    private String filename;
    private Long sizeInBytes;
    private String authorUsername;
    private Long authorId;
    private LocalDateTime uploadTime;

    public UploadEvent() {
    }

    public UploadEvent(Long videoId, String title, String description, String filename,
                       Long sizeInBytes, String authorUsername, Long authorId, LocalDateTime uploadTime) {
        this.videoId = videoId;
        this.title = title;
        this.description = description;
        this.filename = filename;
        this.sizeInBytes = sizeInBytes;
        this.authorUsername = authorUsername;
        this.authorId = authorId;
        this.uploadTime = uploadTime;
    }

    public Long getVideoId() {
        return videoId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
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

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public Long getSizeInBytes() {
        return sizeInBytes;
    }

    public void setSizeInBytes(Long sizeInBytes) {
        this.sizeInBytes = sizeInBytes;
    }

    public String getAuthorUsername() {
        return authorUsername;
    }

    public void setAuthorUsername(String authorUsername) {
        this.authorUsername = authorUsername;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public LocalDateTime getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(LocalDateTime uploadTime) {
        this.uploadTime = uploadTime;
    }

    @Override
    public String toString() {
        return "UploadEvent{" +
                "videoId=" + videoId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", filename='" + filename + '\'' +
                ", sizeInBytes=" + sizeInBytes +
                ", authorUsername='" + authorUsername + '\'' +
                ", authorId=" + authorId +
                ", uploadTime=" + uploadTime +
                '}';
    }
}

