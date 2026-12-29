package cz.zakharchenkoartem.revgate.models;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** The user's GitHub token. Both token values are encrypted, see GitHubTokenService. */
@Entity
@Table(name = "github_tokens")
public class GitHubToken {

    @Id
    private Long userId;

    @Column(nullable = false)
    private String accessToken;

    private Instant accessTokenExpiresAt;

    private String refreshToken;

    protected GitHubToken() {
        // Required by JPA
    }

    public GitHubToken(Long userId, String accessToken, Instant accessTokenExpiresAt, String refreshToken) {
        this.userId = userId;
        this.accessToken = accessToken;
        this.accessTokenExpiresAt = accessTokenExpiresAt;
        this.refreshToken = refreshToken;
    }

    public Long getUserId() {
        return userId;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public Instant getAccessTokenExpiresAt() {
        return accessTokenExpiresAt;
    }

    public String getRefreshToken() {
        return refreshToken;
    }
}
