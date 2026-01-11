package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.*;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

import rs.ac.uns.ftn.springsecurityexample.dto.CommentDto;
import rs.ac.uns.ftn.springsecurityexample.model.Comment;
import rs.ac.uns.ftn.springsecurityexample.model.Post;
import rs.ac.uns.ftn.springsecurityexample.model.User;
import rs.ac.uns.ftn.springsecurityexample.repository.CommentRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.PostRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.UserRepository;
import rs.ac.uns.ftn.springsecurityexample.service.CommentService;


import java.time.LocalDateTime;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Cacheable(value="comments", key="{#postId, #page, #size}")
    public Page<CommentDto> getComments(Long postId, int page, int size) {

        System.out.println("PROVERA ZA CACHE: pozivam bazu za objavu sa id " + postId + " ---");

        Page<Comment> comments = commentRepository.findByPostId(
                postId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );

        return comments.map(c -> new CommentDto(
                c.getId(),
                c.getText(),
                c.getCreatedAt(),
                c.getUser().getId(),
                c.getUser().getUsername()
        ));
    }

    @Override
    @Transactional
    @CacheEvict(value = "comments", allEntries = true)
    public CommentDto addComment(Long postId, String text, String username) {

        if (text == null || text.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment text is required");
        }
        if (text.trim().length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment too long");
        }

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found");
        }

        Comment saved = commentRepository.save(new Comment(text.trim(), user, post));

        return new CommentDto(
                saved.getId(),
                saved.getText(),
                saved.getCreatedAt(),
                saved.getUser().getId(),
                saved.getUser().getUsername()
        );
    }

    public boolean hasReachedCommentLimit(String username) {
        User user = userRepository. findByUsername(username);
        if (user == null) {
            return false;
        }

        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        long recentCommentsCount = commentRepository.countByUserAndCreatedAtAfter(user, oneHourAgo);

        return recentCommentsCount >= 60;
    }

}
