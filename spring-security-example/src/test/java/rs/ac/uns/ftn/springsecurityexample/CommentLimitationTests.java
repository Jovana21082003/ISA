package rs.ac.uns.ftn.springsecurityexample;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import rs.ac.uns.ftn.springsecurityexample.model.Post;
import rs.ac.uns.ftn.springsecurityexample.model.User;
import rs.ac.uns.ftn.springsecurityexample.repository.PostRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.UserRepository;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class CommentLimitationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    private Long postId;
    private final String TEST_USERNAME = "spammer_user";

    @BeforeEach
    public void setup() {
        // kreiaranje korisnika
        User user = userRepository.findByUsername(TEST_USERNAME);
        if (user == null) {
            user = new User();
            user.setUsername(TEST_USERNAME);
            user.setPassword("password123");
            user.setFirstName("Test");
            user.setLastName("User");
            user.setEmail("test@example.com");
            user.setEnabled(true);
            user = userRepository.save(user);
        }

        // krairanje objave
        Post post = new Post();
        post.setTitle("Test Post");
        post.setDescription("Test Description");
        post.setUser(user);
        post.setThumbnailPath("dummy/path/thumb.jpg");
        post.setVideoPath("dummy/path/video.mp4");
        post.setThumbnailSize(100L);
        post.setVideoSize(200L);
        post.setViewCount(0L);

        post = postRepository.save(post);
        this.postId = post.getId();
    }

    @Test
    @WithMockUser(username = "spammer_user", roles = "USER")
    public void testCommentRateLimiting() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();

        System.out.println("------------------------------------------------------");
        System.out.println("--- --------------------------------------------------");
        System.out.println("-------------------------------------------------- ---");
        System.out.println("--- POCETAK TESTA Slanje 60 dozvoljenih komentara  ---");
        System.out.println("------------------------------------------------------");
        System.out.println("------------------------------------------------------");
        System.out.println("------------------------------------------------------");


        // salje 60 komentara
        for (int i = 1; i <= 60; i++) {
            Map<String, String> body = Map.of("text", "Komentar " + i);

            mockMvc.perform(post("/api/posts/" + postId + "/comments")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body)))
                    .andExpect(status().isOk());

            if (i % 10 == 0) System.out.println("Poslato " + i + " komentara");
        }


        System.out.println("----------------------------------------------------------");
        System.out.println("----------------------------------------------------------");
        System.out.println("---------- Pokusaj slanja 61. komentara ------------------");
        System.out.println("----------------------------------------------------------");
        System.out.println("----------------------------------------------------------");

        // slanje 61. komentara
        Map<String, String> bodyOverLimit = Map.of("text", "Nedozvoljeni komentar");

        mockMvc.perform(post("/api/posts/" + postId + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bodyOverLimit)))
                .andExpect(status().isTooManyRequests()); // treba da bude 429

        System.out.println("------------------");
        System.out.println("--- KRAJ TESTA ---");
        System.out.println("------------------");
    }
}