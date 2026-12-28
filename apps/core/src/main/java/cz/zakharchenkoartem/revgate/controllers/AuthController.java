package cz.zakharchenkoartem.revgate.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cz.zakharchenkoartem.revgate.dto.auth.CurrentUserResponse;
import cz.zakharchenkoartem.revgate.models.User;
import cz.zakharchenkoartem.revgate.security.SessionCookieService;
import cz.zakharchenkoartem.revgate.services.UserService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SessionCookieService sessionCookieService;
    private final UserService userService;

    public AuthController(SessionCookieService sessionCookieService, UserService userService) {
        this.sessionCookieService = sessionCookieService;
        this.userService = userService;
    }

    @GetMapping("/me")
    public CurrentUserResponse currentUser(@Parameter(hidden = true) @AuthenticationPrincipal User user) {
        return CurrentUserResponse.from(user);
    }

    /** Logs the user out on all devices. */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        sessionCookieService.read(request)
                .ifPresent(session -> userService.endSessions(session.userId(), session.version()));
        sessionCookieService.clear(response);
    }
}
