package cz.zakharchenkoartem.revgate.security;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import cz.zakharchenkoartem.revgate.configuration.properties.AuthProperties;
import cz.zakharchenkoartem.revgate.exceptions.ApiException;
import cz.zakharchenkoartem.revgate.exceptions.ErrorCode;
import cz.zakharchenkoartem.revgate.models.User;
import cz.zakharchenkoartem.revgate.services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Turns a finished GitHub login into a RevGate session and returns the user to the web app. */
@Component
public class OAuthLoginHandler implements AuthenticationSuccessHandler, AuthenticationFailureHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuthLoginHandler.class);

    private final UserService userService;
    private final SessionCookieService sessionCookieService;
    private final String webUrl;

    public OAuthLoginHandler(UserService userService, SessionCookieService sessionCookieService,
            AuthProperties properties) {
        this.userService = userService;
        this.sessionCookieService = sessionCookieService;
        this.webUrl = properties.webUrl();
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException {
        endOAuthSession(request);
        OAuth2User github = (OAuth2User) authentication.getPrincipal();
        try {
            User user = userService.recordLogin(
                    github.<Number>getAttribute("id").longValue(),
                    github.getAttribute("login"),
                    github.getAttribute("avatar_url"),
                    github.getAttribute("email"));
            sessionCookieService.issue(response, user);
            response.sendRedirect(webUrl + "/dashboard");
        } catch (ApiException e) {
            redirectWithError(response, e.getCode());
        }
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException e) throws IOException {
        log.warn("GitHub login failed: {}", e.getMessage());
        endOAuthSession(request);
        redirectWithError(response, ErrorCode.LOGIN_FAILED);
    }

    private void redirectWithError(HttpServletResponse response, ErrorCode code) throws IOException {
        sessionCookieService.clear(response);
        response.sendRedirect(webUrl + "/login?error=" + code);
    }

    // The servlet session is only needed for the OAuth state while the user is on GitHub
    private static void endOAuthSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
