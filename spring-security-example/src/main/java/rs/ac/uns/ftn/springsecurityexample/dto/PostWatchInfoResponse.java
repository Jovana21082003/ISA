package rs.ac.uns.ftn.springsecurityexample.dto;

import java.time.LocalDateTime;

public class PostWatchInfoResponse {

    public enum State {
        NOT_YET_AVAILABLE,
        LIVE,
        ENDED
    }

    private Long postId;
    private LocalDateTime serverNow;
    private LocalDateTime scheduledAt;
    private Long offsetSeconds;
    private State state;

    public PostWatchInfoResponse() {}

    public PostWatchInfoResponse(Long postId, LocalDateTime serverNow, LocalDateTime scheduledAt, Long offsetSeconds, State state) {
        this.postId = postId;
        this.serverNow = serverNow;
        this.scheduledAt = scheduledAt;
        this.offsetSeconds = offsetSeconds;
        this.state = state;
    }

    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }

    public LocalDateTime getServerNow() { return serverNow; }
    public void setServerNow(LocalDateTime serverNow) { this.serverNow = serverNow; }

    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }

    public Long getOffsetSeconds() { return offsetSeconds; }
    public void setOffsetSeconds(Long offsetSeconds) { this.offsetSeconds = offsetSeconds; }

    public State getState() { return state; }
    public void setState(State state) { this.state = state; }
}