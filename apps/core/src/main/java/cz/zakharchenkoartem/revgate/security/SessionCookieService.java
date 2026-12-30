package cz.zakharchenkoartem.revgate.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.WebUtils;

import cz.zakharchenkoartem.revgate.configuration.properties.AuthProperties;
import cz.zakharchenkoartem.revgate.models.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Keeps the RevGate session as a signed JWT in an HttpOnly cookie. */
@Component
public class SessionCookieService {

    public static final String COOKIE_NAME = "REVGATE_SESSION";

    private static final Logger log = LoggerFactory.getLogger(SessionCookieService.class);
    private static final String VERSION_CLAIM = "ver";
    private static final int MIN_SECRET_BYTES = 32;

    private final SecretKey key;
    private final Duration ttl;
    private final boolean secure;

    public SessionCookieService(AuthProperties properties) {
        this.key = createKey(properties.jwtSecret());
        this.ttl = properties.sessionTtl();
        this.secure = properties.webUrl().startsWith("https://");
    }

    public void issue(HttpServletResponse response, User user) {
        Instant now = Instant.now();
        String jwt = Jwts.builder()
                .subject(user.getId().toString())
                .claim(VERSION_CLAIM, user.getSessionVersion())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(key)
                .compact();
        writeCookie(response, jwt, ttl);
    }

    public void clear(HttpServletResponse response) {
        writeCookie(response, "", Duration.ZERO);
    }

    /**
     * Empty when there is no session, it expired, or its signature is invalid. The
     * caller must still
     * compare the version with the user's current one.
     */
    public Optional<Session> read(HttpServletRequest request) {
        Cookie cookie = WebUtils.getCookie(request, COOKIE_NAME);
        if (cookie == null || !StringUtils.hasText(cookie.getValue())) {
            return Optional.empty();
        }
        try {
            Claims claims = Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(cookie.getValue()).getPayload();
            Integer version = claims.get(VERSION_CLAIM, Integer.class);
            if (version == null) {
                return Optional.empty();
            }
            // Active users stay logged in: the session is renewed in its second half
            boolean renewable = Instant.now().isAfter(claims.getExpiration().toInstant().minus(ttl.dividedBy(2)));
            return Optional.of(new Session(Long.valueOf(claims.getSubject()), version, renewable));
        } catch (JwtException e) {
            return Optional.empty();
        }
    }

    private void writeCookie(HttpServletResponse response, String value, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private static SecretKey createKey(String secret) {
        if (!StringUtils.hasText(secret)) {
            log.warn("JWT_SECRET is not set, using a temporary one: all users are logged out when core restarts");
            return Jwts.SIG.HS256.key().build();
        }
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("JWT_SECRET must have at least " + MIN_SECRET_BYTES + " characters");
        }
        return Keys.hmacShaKeyFor(bytes);
    }

    public record Session(Long userId, int version, boolean renewable) {
    }
}
