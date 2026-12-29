package cz.zakharchenkoartem.revgate.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.zakharchenkoartem.revgate.configuration.properties.AuthProperties;
import cz.zakharchenkoartem.revgate.exceptions.AccountDisabledException;
import cz.zakharchenkoartem.revgate.models.User;
import cz.zakharchenkoartem.revgate.models.UserRole;
import cz.zakharchenkoartem.revgate.repositories.GitHubTokenRepository;
import cz.zakharchenkoartem.revgate.repositories.UserRepository;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final GitHubTokenRepository tokenRepository;
    private final AuthProperties properties;

    public UserService(UserRepository userRepository, GitHubTokenRepository tokenRepository,
            AuthProperties properties) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.properties = properties;
    }

    @Transactional
    public User recordLogin(Long githubId, String login, String avatarUrl, String email) {
        User user = userRepository.findByGithubId(githubId)
                .orElseGet(() -> new User(githubId, initialRole(githubId, login)));
        if (user.isDisabled()) {
            throw new AccountDisabledException();
        }
        if (user.getId() == null) {
            log.info("Creating user {} with role {}", login, user.getRole());
        }
        user.recordLogin(login, avatarUrl, email);
        return userRepository.save(user);
    }

    /** Logs the user out on all devices and deletes the GitHub token. */
    @Transactional
    public void endSessions(Long userId, int sessionVersion) {
        if (userRepository.endSessions(userId, sessionVersion) > 0) {
            tokenRepository.deleteById(userId);
        }
    }

    private UserRole initialRole(Long githubId, String login) {
        boolean superAdmin = properties.initialSuperAdmins().stream()
                .map(String::trim)
                .anyMatch(entry -> matches(entry, githubId, login));
        return superAdmin ? UserRole.SUPER_ADMIN : UserRole.USER;
    }

    private static boolean matches(String entry, Long githubId, String login) {
        return entry.matches("\\d+") ? entry.equals(githubId.toString()) : entry.equalsIgnoreCase(login);
    }
}
