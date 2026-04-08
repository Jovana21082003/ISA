package rs.ac.uns.ftn.springsecurityexample.service;

import org.springframework.web.multipart.MultipartFile;
import rs.ac.uns.ftn.springsecurityexample.dto.PostRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.PostResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PopularPostResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PostWatchInfoResponse;
import java.util.List;

public interface PostService {
    PostResponse createPost(PostRequest request, MultipartFile thumbnail, MultipartFile video, String username);
    List<PostResponse> getAllPosts();
    PostResponse getPostById(Long id);
    byte[] getThumbnail(Long postId);
    byte[] getVideo(Long postId);
    List<PostResponse> getUserPosts(Long userId, String username);
    void likePost(Long postId, String username);
    void unlikePost(Long postId, String username);
    PostResponse getPostById(Long id, String username);
    void incrementViewCount(Long postId);
    List<PopularPostResponse> getPopularFromLastRun();
    PostWatchInfoResponse getWatchInfo(Long postId, String username);
    boolean isInPremiereMode(Long postId);
}

