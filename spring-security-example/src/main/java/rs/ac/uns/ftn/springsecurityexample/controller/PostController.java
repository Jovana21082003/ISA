package rs.ac.uns.ftn.springsecurityexample.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import rs.ac.uns.ftn.springsecurityexample.dto.PostRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.PostResponse;
import rs.ac.uns.ftn.springsecurityexample.service.PostService;
import rs.ac.uns.ftn.springsecurityexample.dto.PostWatchInfoResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PopularPostResponse;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/posts")
@CrossOrigin
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private ObjectMapper objectMapper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PostResponse> createPost(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam(value = "tags", required = false) String tagsJson,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam("thumbnail") MultipartFile thumbnail,
            @RequestParam("video") MultipartFile video,
            @RequestParam(value = "scheduledAt", required = false) String scheduledAtIso,
            Principal principal) {

        try {
            PostRequest request = new PostRequest();
            request.setTitle(title);
            request.setDescription(description);
            request.setLocation(location);
            if (scheduledAtIso != null && !scheduledAtIso.isBlank()) {
                request.setScheduledAt(java.time.LocalDateTime.parse(scheduledAtIso));
            }

            if (tagsJson != null && !tagsJson.isEmpty()) {
                request.setTags(objectMapper.readValue(tagsJson, objectMapper.getTypeFactory().constructCollectionType(java.util.Set.class, String.class)));
            }

            PostResponse response = postService.createPost(request, thumbnail, video, principal.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).header("X-Error", e.getClass().getSimpleName()).build();
        }
    }

    @GetMapping
    // mogu da pristupe i neautentifikovani korisnici
    public ResponseEntity<List<PostResponse>> getAllPosts() {
        List<PostResponse> posts = postService.getAllPosts();
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPostById(@PathVariable Long id, Principal principal) {
        try {
            String username = (principal != null) ? principal.getName() : null;
            PostResponse post = postService.getPostById(id, username);
            return ResponseEntity.ok(post);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/thumbnail")
    public ResponseEntity<byte[]> getThumbnail(@PathVariable Long id) {
        try {
            byte[] thumbnail = postService.getThumbnail(id);
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(thumbnail);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/video")
    public ResponseEntity<byte[]> getVideo(@PathVariable Long id) {
        try {
            byte[] video = postService.getVideo(id);
            return ResponseEntity.ok()
                    .contentType(MediaType.valueOf("video/mp4"))
                    .body(video);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PostResponse>> getUserPosts(@PathVariable Long userId, Principal principal) {
        String username = (principal != null) ? principal.getName() : null;
        List<PostResponse> posts = postService.getUserPosts(userId, username);
        return ResponseEntity.ok(posts);
    }

    @PostMapping("/{id}/likes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> likePost(@PathVariable Long id, Principal principal) {
        postService.likePost(id, principal.getName());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/likes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> unlikePost(@PathVariable Long id, Principal principal) {
        postService.unlikePost(id, principal.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/views")
    public ResponseEntity<Void> incrementViewCount(@PathVariable Long id) {
        try {
            postService.incrementViewCount(id);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/popular")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<PopularPostResponse>> getPopular() {
        return ResponseEntity.ok(postService.getPopularFromLastRun());
    }

    @GetMapping("/{id}/watch-info")
    public ResponseEntity<PostWatchInfoResponse> getWatchInfo(@PathVariable Long id, Principal principal) {
        try {
            String username = (principal != null) ? principal.getName() : null;
            PostWatchInfoResponse info = postService.getWatchInfo(id, username);
            return ResponseEntity.ok(info);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping("/{id}/premiere-mode")
    public ResponseEntity<Map<String, Boolean>> isInPremiereMode(@PathVariable Long id) {
        try {
            boolean inPremiereMode = postService.isInPremiereMode(id);
            return ResponseEntity.ok(Map.of("isInPremiereMode", inPremiereMode));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

}

