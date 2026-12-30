package cz.zakharchenkoartem.revgate.services;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.zakharchenkoartem.revgate.configuration.properties.AuthProperties;
import cz.zakharchenkoartem.revgate.exceptions.AccountDisabledException;
import cz.zakharchenkoartem.revgate.exceptions.LastSuperAdminException;
import cz.zakharchenkoartem.revgate.exceptions.UserNotFoundException;
import cz.zakharchenkoartem.revgate.models.User;
import cz.zakharchenkoartem.revgate.models.UserRole;
import cz.zakharchenkoartem.revgate.models.UserState;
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

    /** @param state only users in this state, or everyone if null */
    public Page<User> getUsers(String search, UserState state, Pageable pageable) {
        Set<UserState> states = state == null ? EnumSet.allOf(UserState.class) : EnumSet.of(state);
        return userRepository.findByLoginContainingIgnoreCaseAndStateIn(search.trim(), states, pageable);
    }

    @Transactional
    public User changeRole(Long userId, UserRole role, User admin) {
        User user = role == UserRole.SUPER_ADMIN ? findUser(userId) : findReplaceableUser(userId);
        user.changeRole(role);
        log.info("{} changed the role of {} to {}", admin.getLogin(), user.getLogin(), role);
        return user;
    }

    @Transactional
    public User changeState(Long userId, UserState state, User admin) {
        User user = state == UserState.ACTIVE ? findUser(userId) : findReplaceableUser(userId);
        user.changeState(state);
        if (user.isDisabled()) {
            // Otherwise the old session would work again after the user is reactivated
            endSessions(user.getId(), user.getSessionVersion());
        }
        log.info("{} changed the state of {} to {}", admin.getLogin(), user.getLogin(), state);
        return user;
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    }

    /**
     * Rejects the last active super admin. The lock stops two admins from demoting each other at the
     * same time, which would leave none.
     */
    private User findReplaceableUser(Long userId) {
        List<User> superAdmins = userRepository.findByRoleAndStateOrderById(UserRole.SUPER_ADMIN, UserState.ACTIVE);
        User user = findUser(userId);
        if (superAdmins.equals(List.of(user))) {
            throw new LastSuperAdminException();
        }
        return user;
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
