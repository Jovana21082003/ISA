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

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping(value = "/api/posts")
@CrossOrigin
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private ObjectMapper objectMapper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<PostResponse> createPost(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam(value = "tags", required = false) String tagsJson,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam("thumbnail") MultipartFile thumbnail,
            @RequestParam("video") MultipartFile video,
            Principal principal) {

        try {
            PostRequest request = new PostRequest();
            request.setTitle(title);
            request.setDescription(description);
            request.setLocation(location);

            if (tagsJson != null && !tagsJson.isEmpty()) {
                request.setTags(objectMapper.readValue(tagsJson, objectMapper.getTypeFactory().constructCollectionType(java.util.Set.class, String.class)));
            }

            PostResponse response = postService.createPost(request, thumbnail, video, principal.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping
   // @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    // mogu da pristupe i ne autentifikovani korisnici
    public ResponseEntity<List<PostResponse>> getAllPosts() {
        List<PostResponse> posts = postService.getAllPosts();
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/{id}")
  //  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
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
    //@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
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
    //@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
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
   // @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<PostResponse>> getUserPosts(@PathVariable Long userId) {
        List<PostResponse> posts = postService.getUserPosts(userId);
        return ResponseEntity.ok(posts);
    }

    @PostMapping("/{id}/likes")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> likePost(@PathVariable Long id, Principal principal) {
        postService.likePost(id, principal.getName());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/likes")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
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

}

