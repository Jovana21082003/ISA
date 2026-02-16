package rs.ac.uns.ftn.springsecurityexample.controller;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.springsecurityexample.model.Post;
import rs.ac.uns.ftn.springsecurityexample.repository.PostRepository;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin
public class HlsController {

    private final PostRepository postRepository;


    private final Path storageRoot = Paths.get("uploads");

    public HlsController(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    private void requireAvailable(Post post) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime scheduled = post.getScheduledAt();

        if (scheduled == null) return;

        if (now.isBefore(scheduled)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Video is not available yet");
        }

        if (post.getScheduledAt() != null && now.isBefore(post.getScheduledAt())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Video is not available yet");
        }
        if (post.getDurationSeconds() != null) {
            LocalDateTime endTime = scheduled.plusSeconds(post.getDurationSeconds());

            if (now.isAfter(endTime)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Live has ended"
                );
            }
        }
    }

    @GetMapping(value = "/{id}/hls/master.m3u8", produces = "application/vnd.apple.mpegurl")
    public ResponseEntity<Resource> getMaster(@PathVariable Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        requireAvailable(post);

        Path path = storageRoot.resolve("hls").resolve("post-" + id).resolve("master.m3u8");
        Resource res = new FileSystemResource(path.toFile());
        if (!res.exists()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .contentType(MediaType.parseMediaType("application/vnd.apple.mpegurl"))
                .body(res);
    }

    @GetMapping("/{id}/hls/{fileName:.+}")
    public ResponseEntity<Resource> getHlsFile(@PathVariable Long id, @PathVariable String fileName) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        requireAvailable(post);

        Path base = storageRoot.resolve("hls").resolve("post-" + id).normalize();
        Path path = base.resolve(fileName).normalize();


        if (!path.startsWith(base)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Resource res = new FileSystemResource(path.toFile());
        if (!res.exists()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .contentType(MediaType.parseMediaType(contentTypeFor(fileName)))
                .body(res);
    }

    private String contentTypeFor(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".m3u8")) return "application/vnd.apple.mpegurl";
        if (lower.endsWith(".ts")) return "video/mp2t";
        if (lower.endsWith(".m4s")) return "video/iso.segment";
        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }
}