package rs.ac.uns.ftn.springsecurityexample.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.springsecurityexample.model.Comment;
import rs.ac.uns.ftn.springsecurityexample.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface CommentRepository extends JpaRepository<Comment,Long> {
    Page<Comment> findByPostId(Long postId,
                               Pageable pageable);
    long countByUserAndCreatedAtAfter(User user, LocalDateTime timestamp);
}
