package rs.ac.uns.ftn.springsecurityexample;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import rs.ac.uns.ftn.springsecurityexample.model.Role;
import rs.ac.uns.ftn.springsecurityexample.model.User;
import rs.ac.uns.ftn.springsecurityexample.repository.RoleRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.UserRepository;

import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthLoginIntegrationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private BCryptPasswordEncoder passwordEncoder;

    private static final String LOGIN_URL = "/auth/login";

    @BeforeEach
    void setup() {
        // cleanup test user
        User existing = userRepository.findByEmail("inactive@test.com");
        if (existing != null) {
            userRepository.delete(existing);
        }
    }


    @Test
    void login_shouldFail_whenUserIsNotActivated() throws Exception {
        List<Role> found = roleRepository.findByName("ROLE_USER");
        Role roleUser;

        if (found == null || found.isEmpty()) {
            roleUser = new Role();
            roleUser.setName("ROLE_USER");
            roleUser = roleRepository.save(roleUser);
        } else {
            roleUser = found.get(0);
        }


        User u = new User();
        u.setEmail("inactive@test.com");
        u.setUsername("inactive");
        u.setFirstName("Test");
        u.setLastName("User");
        u.setPassword(passwordEncoder.encode("Abc123!@"));
        u.setEnabled(false);
        u.setRoles(List.of(roleUser));
        userRepository.save(u);

        String loginBody = objectMapper.writeValueAsString(Map.of(
                "email", "inactive@test.com",
                "password", "Abc123!@"
        ));

        mockMvc.perform(post(LOGIN_URL)

                        .header("X-Forwarded-For", "10.0.0.2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))

                .andExpect(status().isUnauthorized());
    }


    @Test
    void login_rateLimit_shouldReturn429_onSixthAttempt() throws Exception {
        String loginBody = objectMapper.writeValueAsString(Map.of(
                "email", "admin@example.com",
                "password", "wrong-password"
        ));

        // isti IP za svih 6 zahteva
        String ip = "10.0.0.1";

        for (int i = 1; i <= 5; i++) {
            mockMvc.perform(post(LOGIN_URL)
                            .header("X-Forwarded-For", ip)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginBody))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post(LOGIN_URL)
                        .header("X-Forwarded-For", ip)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Too many login attempts. Try again later."));
    }
}
