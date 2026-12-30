package cz.zakharchenkoartem.revgate.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import cz.zakharchenkoartem.revgate.exceptions.AccountDisabledException;
import cz.zakharchenkoartem.revgate.models.User;
import cz.zakharchenkoartem.revgate.repositories.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Authenticates requests from the session cookie. The user is loaded from the
 * database each time,
 * so logging out, disabling an account or changing its role takes effect
 * immediately.
 */
public class SessionAuthenticationFilter extends OncePerRequestFilter {

    private final SessionCookieService sessionCookieService;
    private final UserRepository userRepository;
    private final SecurityErrorHandler errorHandler;
    private final RequestMatcher publicEndpoints;

    public SessionAuthenticationFilter(SessionCookieService sessionCookieService, UserRepository userRepository,
            SecurityErrorHandler errorHandler, RequestMatcher publicEndpoints) {
        this.sessionCookieService = sessionCookieService;
        this.userRepository = userRepository;
        this.errorHandler = errorHandler;
        this.publicEndpoints = publicEndpoints;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return publicEndpoints.matches(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        SessionCookieService.Session session = sessionCookieService.read(request).orElse(null);
        User user = session == null ? null : userRepository.findById(session.userId()).orElse(null);
        if (user != null && user.isDisabled()) {
            sessionCookieService.clear(response);
            errorHandler.sendError(request, response, new AccountDisabledException());
            return;
        }
        if (user != null && user.getSessionVersion() == session.version()) {
            if (session.renewable()) {
                sessionCookieService.issue(response, user);
            }
            authenticate(user);
        }
        chain.doFilter(request, response);
    }

    private static void authenticate(User user) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(user, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole()))));
        SecurityContextHolder.setContext(context);
    }
}
