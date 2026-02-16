package rs.ac.uns.ftn.springsecurityexample.security.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import rs.ac.uns.ftn.springsecurityexample.metrics.ActiveUsers24hTracker;
import java.io.IOException;

@Component
public class ActiveUsersFilter extends OncePerRequestFilter {

    private final ActiveUsers24hTracker tracker;

    public ActiveUsersFilter(ActiveUsers24hTracker tracker) {
        this.tracker = tracker;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getName() != null) {
            // auth.getName() je često username/email; može i userId ako ga tako mapiraš
            tracker.markActive(auth.getName());
        }

        filterChain.doFilter(request, response);
    }
}