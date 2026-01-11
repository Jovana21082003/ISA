package rs.ac.uns.ftn.springsecurityexample.dto;

import java.time.LocalDateTime;

public record CommentDto(
        Long id,
        String text,
        LocalDateTime createdAt,
        Long userId,
        String username
) {}