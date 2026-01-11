package rs.ac.uns.ftn.springsecurityexample.dto;

import java.time.LocalDateTime;


public class CommentDto {

    private Long id;
    private String text;
    private LocalDateTime createdAt;
    private Long userId;
    private String username;

    public CommentDto() {
    }

    public CommentDto(Long id, String text, LocalDateTime createdAt, Long userId, String username) {
        this.id = id;
        this.text = text;
        this.createdAt = createdAt;
        this.userId = userId;
        this.username = username;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}