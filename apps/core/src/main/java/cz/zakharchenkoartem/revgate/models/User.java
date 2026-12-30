package cz.zakharchenkoartem.revgate.models;

import java.time.Instant;

import org.hibernate.annotations.DynamicUpdate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Updates only changed columns, so a login cannot restore a role or state an admin has just changed
@DynamicUpdate
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Long githubId;

    @Column(nullable = false)
    private String login;

    private String avatarUrl;

    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserState state = UserState.ACTIVE;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    private Instant lastLoginAt;

    // Changed only by UserRepository.endSessions, so saving a user cannot restore
    // an old value
    @Column(nullable = false, updatable = false)
    private int sessionVersion;

    protected User() {
        // Required by JPA
    }

    public User(Long githubId, UserRole role) {
        this.githubId = githubId;
        this.role = role;
    }

    /**
     * Refreshes the data GitHub owns; the user may have changed it since the last
     * login.
     */
    public void recordLogin(String login, String avatarUrl, String email) {
        this.login = login;
        this.avatarUrl = avatarUrl;
        this.email = email;
        this.lastLoginAt = Instant.now();
    }

    public void changeRole(UserRole role) {
        this.role = role;
    }

    public void changeState(UserState state) {
        this.state = state;
    }

    public boolean isDisabled() {
        return state == UserState.DISABLED;
    }

    public Long getId() {
        return id;
    }

    public Long getGithubId() {
        return githubId;
    }

    public String getLogin() {
        return login;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public UserState getState() {
        return state;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getLastLoginAt() {
        return lastLoginAt;
    }

    public int getSessionVersion() {
        return sessionVersion;
    }
}
