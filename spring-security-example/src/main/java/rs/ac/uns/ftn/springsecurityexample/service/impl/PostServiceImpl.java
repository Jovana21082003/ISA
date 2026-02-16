package rs.ac.uns.ftn.springsecurityexample.service.impl;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import rs.ac.uns.ftn.springsecurityexample.dto.PostRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.PostResponse;
import rs.ac.uns.ftn.springsecurityexample.exception.FileStorageException;
import rs.ac.uns.ftn.springsecurityexample.exception.FileUploadException;
import rs.ac.uns.ftn.springsecurityexample.model.Post;
import rs.ac.uns.ftn.springsecurityexample.model.PostLike;
import rs.ac.uns.ftn.springsecurityexample.model.User;
import rs.ac.uns.ftn.springsecurityexample.repository.PostRepository;
import rs.ac.uns.ftn.springsecurityexample.service.PostService;
import rs.ac.uns.ftn.springsecurityexample.service.UserService;
import rs.ac.uns.ftn.springsecurityexample.repository.PostLikeRepository;
import rs.ac.uns.ftn.springsecurityexample.dto.PopularPostResponse;
import rs.ac.uns.ftn.springsecurityexample.model.PostViewEvent;
import rs.ac.uns.ftn.springsecurityexample.repository.PostViewEventRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.PopularVideosRunRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.PopularVideosEntryRepository;
import rs.ac.uns.ftn.springsecurityexample.model.PopularVideosRun;
import rs.ac.uns.ftn.springsecurityexample.model.PopularVideosEntry;
import rs.ac.uns.ftn.springsecurityexample.repository.UserRepository;
import rs.ac.uns.ftn.springsecurityexample.service.transcoding.FfmpegHlsTranscoder;
import rs.ac.uns.ftn.springsecurityexample.dto.TranscodingJobMessage;
import rs.ac.uns.ftn.springsecurityexample.model.TranscodingTask;
import rs.ac.uns.ftn.springsecurityexample.repository.TranscodingTaskRepository;
import rs.ac.uns.ftn.springsecurityexample.service.TranscodingPublisherService;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import rs.ac.uns.ftn.springsecurityexample.dto.PostWatchInfoResponse;
@Service
public class PostServiceImpl implements PostService {

    private static final long MAX_VIDEO_SIZE = 200 * 1024 * 1024;
    private static final int UPLOAD_TIMEOUT_SECONDS = 120;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private PostLikeRepository postLikeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;
    @Autowired
    private PostViewEventRepository postViewEventRepository;
    @Autowired
    private PopularVideosRunRepository popularRunRepository;
    @Autowired
    private PopularVideosEntryRepository popularEntryRepository;

    @Autowired
    private TranscodingTaskRepository transcodingTaskRepository;

    @Autowired
    private TranscodingPublisherService transcodingPublisher;

    @Autowired
    private FfmpegHlsTranscoder hlsTranscoder;

    private final Path fileStorageLocation;
    private final ExecutorService executorService;

    public PostServiceImpl(@Value("${file.storage.path:uploads}") String storagePath) {
        this.fileStorageLocation = Paths.get(storagePath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
            Files.createDirectories(this.fileStorageLocation.resolve("videos"));
            Files.createDirectories(this.fileStorageLocation.resolve("thumbnails"));
            Files.createDirectories(this.fileStorageLocation.resolve("hls"));
            Files.createDirectories(this.fileStorageLocation.resolve("transcoded"));
        } catch (Exception ex) {
            throw new FileStorageException("Could not create upload directory", ex);
        }
        this.executorService = Executors.newFixedThreadPool(10);
    }

    @Override
    @Transactional(timeout = 120)
    public PostResponse createPost(PostRequest request, MultipartFile thumbnail, MultipartFile video, String username) {

        if (video == null || video.isEmpty()) {
            throw new FileUploadException("Video file is required");
        }

        if (thumbnail == null || thumbnail.isEmpty()) {
            throw new FileUploadException("Thumbnail file is required");
        }

        if (video.getSize() > MAX_VIDEO_SIZE) {
            throw new FileUploadException("Video size exceeds maximum limit of 200MB");
        }

        if (video.getContentType() == null || !"video/mp4".equals(video.getContentType())) {
            throw new FileUploadException("Only MP4 video format is allowed");
        }

        User user = userService.findByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setDescription(request.getDescription());
        post.setTags(request.getTags());
        post.setLocation(request.getLocation());
        post.setUser(user);
        post.setCreatedAt(LocalDateTime.now());
        if (request.getScheduledAt() != null) {
            post.setScheduledAt(request.getScheduledAt());
        }
        boolean isScheduled = (request.getScheduledAt() != null);
        post.setVideoSize(video.getSize());
        post.setThumbnailSize(thumbnail.getSize());


        String videoFileName = null;
        String thumbnailFileName = null;

        try {
            Future<String> thumbnailUploadFuture = executorService.submit(() -> storeFile(thumbnail, "thumbnails"));

            Future<String> videoUploadFuture = executorService.submit(() -> storeFile(video, "videos"));

            thumbnailFileName = thumbnailUploadFuture.get(UPLOAD_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            videoFileName = videoUploadFuture.get(UPLOAD_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            post.setThumbnailPath(thumbnailFileName);
            post.setVideoPath(videoFileName);

            Post savedPost = postRepository.save(post);


            String inputMp4Path = this.fileStorageLocation
                    .resolve("videos")
                    .resolve(videoFileName)
                    .toString();

            long durationSec = hlsTranscoder.probeDurationSeconds(inputMp4Path);
            savedPost.setDurationSeconds(durationSec);
            savedPost = postRepository.save(savedPost);


            if (isScheduled) {
                String hlsOutputDir = this.fileStorageLocation
                        .resolve("hls")
                        .resolve("post-" + savedPost.getId())
                        .toString();

                try {
                    hlsTranscoder.transcodeToHls720p(inputMp4Path, hlsOutputDir);

                } catch (Exception e) {
                    deleteFile(thumbnailFileName, "thumbnails");
                    deleteFile(videoFileName, "videos");
                    deleteHlsFolder(savedPost.getId());
                    throw new FileStorageException("Failed to transcode video to HLS", e);
                }
            }


            if (!isScheduled) {
                String relativeInputPath = "videos/" + savedPost.getVideoPath();

                TranscodingTask task = new TranscodingTask();
                task.setPostId(savedPost.getId());
                task.setInputPath(relativeInputPath);
                task.setStatus(TranscodingTask.Status.PENDING);

                task = transcodingTaskRepository.save(task);

                savedPost.setTranscodingStatus(Post.TranscodingStatus.PENDING);
                postRepository.save(savedPost);

                final Long postIdFinal = savedPost.getId();
                final String inputPathFinal = relativeInputPath;
                final Long taskIdFinal = task.getId();

                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        transcodingPublisher.publish(
                                new TranscodingJobMessage(taskIdFinal, postIdFinal, inputPathFinal)
                        );
                    }
                });
            } else {

                savedPost.setTranscodingStatus(Post.TranscodingStatus.DONE); // ili null / N/A
                savedPost = postRepository.save(savedPost);
            }

            return new PostResponse(savedPost);

        } catch (TimeoutException e) {
            if (thumbnailFileName != null) {
                deleteFile(thumbnailFileName, "thumbnails");
            }
            if (videoFileName != null) {
                deleteFile(videoFileName, "videos");
            }
            throw new FileUploadException("Upload timeout exceeded. Operation rolled back.");
        } catch (InterruptedException | ExecutionException e) {
            if (thumbnailFileName != null) {
                deleteFile(thumbnailFileName, "thumbnails");
            }
            if (videoFileName != null) {
                deleteFile(videoFileName, "videos");
            }
            throw new FileUploadException("Upload failed: " + e.getMessage(), e);
        } catch (Exception e) {
            if (thumbnailFileName != null) {
                deleteFile(thumbnailFileName, "thumbnails");
            }
            if (videoFileName != null) {
                deleteFile(videoFileName, "videos");
            }
            throw new FileStorageException("Failed to create post", e);
        }
    }

    private void deleteHlsFolder(Long postId) {
        try {
            Path dir = this.fileStorageLocation.resolve("hls").resolve("post-" + postId);
            if (!Files.exists(dir)) return;


            Files.walk(dir)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> {
                        try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                    });
        } catch (IOException ignored) {
        }
    }
    private String storeFile(MultipartFile file, String subDirectory) {
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

        try {
            if (fileName.contains("..")) {
                throw new FileStorageException("Invalid file path: " + fileName);
            }

            Path targetLocation = this.fileStorageLocation.resolve(subDirectory).resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return fileName;
        } catch (IOException ex) {
            throw new FileStorageException("Could not store file " + fileName, ex);
        }
    }

    private void deleteFile(String fileName, String subDirectory) {
        try {
            Path filePath = this.fileStorageLocation.resolve(subDirectory).resolve(fileName);
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            // Ignore deletion errors during rollback
        }
    }

    @Override
    public List<PostResponse> getAllPosts() {
        return postRepository.findAllAvailableOrderByCreatedAtDesc()
                .stream()
                .map(PostResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    public PostResponse getPostById(Long id, String username) {
        Post post = postRepository. findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        PostResponse response = new PostResponse(post);
        long likeCount = postLikeRepository.countByPostId(id);
        response.setLikeCount(likeCount);

        // ako je korisnik ulogovan, proveri da li je lajkovao post
        if (username != null) {
            User user = userService.findByUsername(username);
            if (user != null) {
                boolean likedByMe = postLikeRepository.existsByPostIdAndUserId(id, user.getId());
                response.setLikedByMe(likedByMe);
            } else {
                response.setLikedByMe(false);
            }
        } else {
            // neautentifikovani korisnik ne moye da lajkuje
            response.setLikedByMe(false);
        }

        return response;
    }

    @Override
    public PostResponse getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));
        return new PostResponse(post);
    }

    @Override
    @Cacheable(value = "thumbnails", key = "#postId")
    public byte[] getThumbnail(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        String path = (post.isThumbnailCompressed() && post.getCompressedThumbnailPath() != null
                && !post.getCompressedThumbnailPath().isBlank())
                ? post.getCompressedThumbnailPath()
                : post.getThumbnailPath();
        LocalDateTime cutoff = LocalDateTime.now().minusMonths(1);
        try {
            Path filePath = this.fileStorageLocation
                    .resolve("thumbnails")
                    .resolve(path)
                    .normalize();

            return Files.readAllBytes(filePath);
        } catch (IOException ex) {
            throw new FileStorageException("Could not read thumbnail file", ex);
        }
    }

    @Override
    public byte[] getVideo(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        LocalDateTime now = LocalDateTime.now();
        if (post.getScheduledAt() != null && now.isBefore(post.getScheduledAt())) {
            throw new SecurityException("Video is not available yet.");
        }

        try {
            Path filePath;

            if (post.getTranscodingStatus() == Post.TranscodingStatus.DONE
                    && post.getTranscodedVideoPath() != null) {

                System.out.println("USING TRANSCODED: " + post.getTranscodedVideoPath());
                filePath = this.fileStorageLocation.resolve(post.getTranscodedVideoPath());
            } else {
                System.out.println("USING ORIGINAL: " + post.getVideoPath());
                filePath = this.fileStorageLocation.resolve("videos").resolve(post.getVideoPath());
            }

            return Files.readAllBytes(filePath);
        } catch (IOException ex) {
            throw new FileStorageException("Could not read video file", ex);
        }
    }

    @Override
    public List<PostResponse> getUserPosts(Long userId, String username) {
        boolean isOwner = false;

        if (username != null) {

            User me = userRepository.findByUsername(username);

            isOwner = (me != null && me.getId().equals(userId));
        }

        List<Post> posts = isOwner
                ? postRepository.findUserAllOrderByCreatedAtDesc(userId)
                : postRepository.findUserAvailableOrderByCreatedAtDesc(userId);

        return posts.stream().map(PostResponse::new).collect(Collectors.toList());
    }


    @Override
    @Transactional
    public void likePost(Long postId, String username) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        User user = userService.findByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        // idempotentno
        if (postLikeRepository.existsByPostIdAndUserId(postId, user.getId())) {
            return;
        }

        try {
            postLikeRepository.save(new PostLike(post, user));
        } catch (DataIntegrityViolationException ex) {

        }
    }

    @Override
    @Transactional
    public void unlikePost(Long postId, String username) {
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        postLikeRepository.deleteByPostIdAndUserId(postId, user.getId());
    }

    @Override
    @Transactional
    public void incrementViewCount(Long postId) {
        // Use pessimistic locking to ensure thread-safe increment
        Post post = postRepository.findByIdWithLock(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        post.setViewCount(post.getViewCount() + 1);
        postRepository.save(post);
        postViewEventRepository.save(new PostViewEvent(post, LocalDateTime.now()));
    }

    @Override
    public List<PopularPostResponse> getPopularFromLastRun() {
        PopularVideosRun lastRun = popularRunRepository.findTopByOrderByRunAtDesc()
                .orElse(null);

        if (lastRun == null) {
            return List.of(); // nema jos ETL run-a
        }

        List<PopularVideosEntry> entries = popularEntryRepository.findByRunIdOrderByRankAsc(lastRun.getId());

        return entries.stream()
                .map(e -> new PopularPostResponse(new PostResponse(e.getPost()), e.getScore(), e.getRank()))
                .collect(Collectors.toList());
    }

    @Override
    public PostWatchInfoResponse getWatchInfo(Long postId, String username) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime scheduledAt = post.getScheduledAt();

        // ako nije zakazan -> odmah ide u LIVE
        if (scheduledAt == null) {
            return new PostWatchInfoResponse(
                    post.getId(),
                    now,
                    null,
                    0L,
                    PostWatchInfoResponse.State.LIVE
            );
        }

        // jos nije vreme
        if (now.isBefore(scheduledAt)) {
            return new PostWatchInfoResponse(
                    post.getId(),
                    now,
                    scheduledAt,
                    0L,
                    PostWatchInfoResponse.State.NOT_YET_AVAILABLE
            );
        }

        long offsetSeconds = Duration.between(scheduledAt, now).getSeconds();

        // na osnovu trajanja se postavi "ENDED"
        if (post.getDurationSeconds() != null && offsetSeconds >= post.getDurationSeconds()) {
            return new PostWatchInfoResponse(
                    post.getId(),
                    now,
                    scheduledAt,
                    offsetSeconds,
                    PostWatchInfoResponse.State.ENDED
            );
        }

        return new PostWatchInfoResponse(
                post.getId(),
                now,
                scheduledAt,
                offsetSeconds,
                PostWatchInfoResponse.State.LIVE
        );
    }

    @Override
    public boolean isInPremiereMode(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        // If no scheduled time, it's not a premiere
        if (post.getScheduledAt() == null) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime scheduledAt = post.getScheduledAt();

        // If not yet started, not in premiere mode
        if (now.isBefore(scheduledAt)) {
            return false;
        }

        // If video has ended, not in premiere mode
        if (post.getDurationSeconds() != null) {
            LocalDateTime premiereEnd = scheduledAt.plusSeconds(post.getDurationSeconds());
            if (now.isAfter(premiereEnd)) {
                return false;
            }
        }

        // Video is scheduled and currently playing (in premiere window)
        return true;
    }
}

