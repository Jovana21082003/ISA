package rs.ac.uns.ftn.springsecurityexample.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import rs.ac.uns.ftn.springsecurityexample.service.CommentService;
import rs.ac.uns.ftn.springsecurityexample.dto.CommentDto;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    //svi mogu da citaju komentare
    @GetMapping
    public Page<CommentDto> getComments(@PathVariable Long postId,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "5") int size) {
        return commentService.getComments(postId, page, size);
    }

    //samo prijavljeni korisnici mogu da ostave komentare
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<? > addComment(@PathVariable Long postId,
                                         @RequestBody Map<String, String> body,
                                         Principal principal) {

        // provera limita za komentarisanje
        if (commentService.hasReachedCommentLimit(principal.getName())) {
            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    . body(Map.of("error", "You have reached the comment limit (60 per hour)"));
        }

        CommentDto comment = commentService.addComment(postId, body. get("text"), principal.getName());
        return ResponseEntity.ok(comment);
    }
}

