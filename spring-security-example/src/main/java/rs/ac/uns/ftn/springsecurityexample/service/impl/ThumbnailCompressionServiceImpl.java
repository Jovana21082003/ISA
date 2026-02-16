package rs.ac.uns.ftn.springsecurityexample.service.impl;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.springsecurityexample.model.Post;
import rs.ac.uns.ftn.springsecurityexample.repository.PostRepository;
import rs.ac.uns.ftn.springsecurityexample.service.ThumbnailCompressionService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ThumbnailCompressionServiceImpl implements ThumbnailCompressionService {

    private final PostRepository postRepository;

    private final Path storageRoot = Paths.get("uploads").toAbsolutePath().normalize();

    public ThumbnailCompressionServiceImpl(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Override
    @Transactional
    public int compressThumbnailsOlderThanOneMonth() {
        LocalDateTime cutoff = LocalDateTime.now().minusMonths(1);
        List<Post> posts = postRepository.findByThumbnailCompressedFalseAndCreatedAtBefore(cutoff);

        Path thumbsDir = storageRoot.resolve("thumbnails");
        Path compressedDir = thumbsDir.resolve("compressed");

        try {
            Files.createDirectories(compressedDir);
        } catch (Exception e) {
            throw new RuntimeException("Cannot create compressed thumbnails dir", e);
        }

        int success = 0;

        for (Post p : posts) {
            try {
                if (p.getThumbnailPath() == null || p.getThumbnailPath().isBlank()) {
                    continue;
                }

                Path original = thumbsDir.resolve(p.getThumbnailPath());

                if (!Files.exists(original)) {
                    continue;
                }

                String outName = "post_" + p.getId() + ".jpg";
                Path out = compressedDir.resolve(outName);

                Thumbnails.of(original.toFile())
                        .scale(1.0)
                        .outputFormat("jpg")
                        .outputQuality(0.7)
                        .toFile(out.toFile());

                p.setCompressedThumbnailPath("compressed/" + outName);
                p.setThumbnailCompressed(true);
                p.setThumbnailCompressedAt(LocalDateTime.now());

                postRepository.save(p);

                success++;
            } catch (Exception ex) {
            }
        }
        return success;
    }
}