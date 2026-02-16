package rs.ac.uns.ftn.springsecurityexample.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import rs.ac.uns.ftn.springsecurityexample.service.CommentService;
import rs.ac.uns.ftn.springsecurityexample.service.PostService;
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

    @Autowired
    private PostService postService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }
    private static final int COMMENT_PAGE_SIZE = 6;

    //svi mogu da citaju komentare
    @GetMapping
    public Page<CommentDto> getComments(@PathVariable Long postId,
                                        @RequestParam(defaultValue = "0") int page) {
        return commentService.getComments(postId, page, COMMENT_PAGE_SIZE);
    }

    //samo prijavljeni korisnici mogu da ostave komentare
    @PreAuthorize("isAuthenticated()")
    @PostMapping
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

        // If this is a scheduled video in premiere mode, broadcast the comment via WebSocket
        try {
            boolean inPremiereMode = postService.isInPremiereMode(postId);
            System.out.println("Post " + postId + " in premiere mode: " + inPremiereMode);

            if (inPremiereMode) {
                String topic = "/topic/premiere/" + postId + "/comments";
                System.out.println("Broadcasting comment to topic: " + topic);
                System.out.println("Comment data: " + comment);
                messagingTemplate.convertAndSend(topic, comment);
                System.out.println("Comment broadcasted successfully");
            }
        } catch (Exception e) {
            // Log error but don't fail the request if WebSocket broadcast fails
            System.err.println("Failed to broadcast comment via WebSocket: " + e.getMessage());
            e.printStackTrace();
        }

        return ResponseEntity.ok(comment);
    }
}

