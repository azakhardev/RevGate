package cz.zakharchenkoartem.revgate.services;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.encrypt.AesGcmBytesEncryptor;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;

import cz.zakharchenkoartem.revgate.configuration.properties.AuthProperties;
import cz.zakharchenkoartem.revgate.exceptions.GitHubAuthorizationRequiredException;
import cz.zakharchenkoartem.revgate.exceptions.GitHubUnavailableException;
import cz.zakharchenkoartem.revgate.models.GitHubToken;
import cz.zakharchenkoartem.revgate.repositories.GitHubTokenRepository;

/** Stores the users' GitHub tokens encrypted and keeps them valid. */
@Service
public class GitHubTokenService {

    private static final Logger log = LoggerFactory.getLogger(GitHubTokenService.class);

    // Separates the encryption key from the session signing key; changing it makes
    // stored tokens unreadable
    private static final String KEY_SALT = "7265766761746520676974687562";

    // Refreshing slightly early keeps a token from expiring while it is being used
    private static final Duration EXPIRY_MARGIN = Duration.ofMinutes(5);

    private final GitHubTokenRepository repository;
    private final GitHubUserClient client;
    private final BytesEncryptor encryptor;

    public GitHubTokenService(GitHubTokenRepository repository, GitHubUserClient client, AuthProperties properties) {
        this.repository = repository;
        this.client = client;
        // Without JWT_SECRET sessions end on restart, so the tokens do not have to
        // survive it either
        String secret = StringUtils.hasText(properties.jwtSecret()) ? properties.jwtSecret()
                : KeyGenerators.string().generateKey() + KeyGenerators.string().generateKey();
        this.encryptor = AesGcmBytesEncryptor.withPassword(secret, KEY_SALT).build(); // 256-bit key
    }

    /** Replaces the user's previous token. */
    @Transactional
    public void store(Long userId, String accessToken, Instant expiresAt, String refreshToken) {
        repository.save(new GitHubToken(userId, encrypt(accessToken), expiresAt,
                refreshToken == null ? null : encrypt(refreshToken)));
    }

    /** Returns a valid access token, refreshed when necessary. */
    @Transactional
    public String getAccessToken(Long userId) {
        GitHubToken token = repository.findForUpdate(userId).orElseThrow(GitHubAuthorizationRequiredException::new);
        // The row stays locked while refreshing, because GitHub accepts each refresh
        // token only once
        return isExpired(token) ? refresh(token) : decrypt(token.getAccessToken());
    }

    private String refresh(GitHubToken token) {
        if (token.getRefreshToken() == null) {
            throw new GitHubAuthorizationRequiredException();
        }
        GitHubUserClient.RefreshedToken refreshed;
        try {
            refreshed = client.refreshToken(decrypt(token.getRefreshToken()));
        } catch (RestClientException e) {
            throw new GitHubUnavailableException(e);
        }
        if (refreshed.accessToken() == null) {
            log.info("GitHub refused to refresh the token of user {}: {}", token.getUserId(), refreshed.error());
            throw new GitHubAuthorizationRequiredException();
        }
        store(token.getUserId(), refreshed.accessToken(), Instant.now().plusSeconds(refreshed.expiresIn()),
                refreshed.refreshToken());
        return refreshed.accessToken();
    }

    private String encrypt(String value) {
        return HexFormat.of().formatHex(encryptor.encrypt(value.getBytes(StandardCharsets.UTF_8)));
    }

    private String decrypt(String value) {
        try {
            return new String(encryptor.decrypt(HexFormat.of().parseHex(value)), StandardCharsets.UTF_8);
        } catch (IllegalStateException | IllegalArgumentException e) {
            // JWT_SECRET has changed since the token was stored
            throw new GitHubAuthorizationRequiredException();
        }
    }

    private static boolean isExpired(GitHubToken token) {
        Instant expiresAt = token.getAccessTokenExpiresAt();
        return expiresAt != null && Instant.now().isAfter(expiresAt.minus(EXPIRY_MARGIN));
    }
}
