package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.CommentDto;
import org.springframework.data.domain.Page;

public interface CommentService {
    Page<CommentDto> getComments(Long postId, int page, int size);
    CommentDto addComment(Long postId, String text, String username);
}
