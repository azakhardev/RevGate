package cz.zakharchenkoartem.revgate.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import cz.zakharchenkoartem.revgate.configuration.properties.AuthProperties;
import cz.zakharchenkoartem.revgate.exceptions.AccountDisabledException;
import cz.zakharchenkoartem.revgate.exceptions.LastSuperAdminException;
import cz.zakharchenkoartem.revgate.models.User;
import cz.zakharchenkoartem.revgate.models.UserRole;
import cz.zakharchenkoartem.revgate.models.UserState;
import cz.zakharchenkoartem.revgate.repositories.GitHubTokenRepository;
import cz.zakharchenkoartem.revgate.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private GitHubTokenRepository tokenRepository;

    private UserService userService;

    private final User admin = user(1L, UserRole.SUPER_ADMIN);
    private final User otherAdmin = user(2L, UserRole.SUPER_ADMIN);

    @BeforeEach
    void setUp() {
        AuthProperties properties = new AuthProperties(null, Duration.ofHours(8), "http://localhost:5173",
                List.of("100", " Boss "));
        userService = new UserService(userRepository, tokenRepository, properties);
    }

    @ParameterizedTest
    @EnumSource(names = { "TEAM_ADMIN", "USER" })
    void lastSuperAdminCannotBeDemoted(UserRole role) {
        activeSuperAdmins(admin);

        assertThatThrownBy(() -> userService.changeRole(1L, role, admin)).isInstanceOf(LastSuperAdminException.class);
        assertThat(admin.getRole()).isEqualTo(UserRole.SUPER_ADMIN);
    }

    @Test
    void lastSuperAdminCannotBeDisabled() {
        activeSuperAdmins(admin);

        assertThatThrownBy(() -> userService.changeState(1L, UserState.DISABLED, admin))
                .isInstanceOf(LastSuperAdminException.class);
        assertThat(admin.isDisabled()).isFalse();
    }

    @Test
    void superAdminCanBeDemotedWhenAnotherRemains() {
        activeSuperAdmins(admin, otherAdmin);

        assertThat(userService.changeRole(1L, UserRole.USER, admin).getRole()).isEqualTo(UserRole.USER);
    }

    @Test
    void disablingUserEndsSessionsAndDeletesGitHubToken() {
        User user = user(3L, UserRole.USER);
        activeSuperAdmins(admin);
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(userRepository.endSessions(3L, 0)).thenReturn(1);

        assertThat(userService.changeState(3L, UserState.DISABLED, admin).isDisabled()).isTrue();
        verify(tokenRepository).deleteById(3L);
    }

    @Test
    void disabledUserCannotLogIn() {
        User user = user(3L, UserRole.USER);
        user.changeState(UserState.DISABLED);
        when(userRepository.findByGithubId(3L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.recordLogin(3L, "dev", null, null))
                .isInstanceOf(AccountDisabledException.class);
        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({
            "100, anyone, SUPER_ADMIN", // Listed by ID
            "200, boss,   SUPER_ADMIN", // Listed by login, case-insensitive
            "200, 100,    USER", // A number in the list is an ID, never a login
            "200, dev,    USER"
    })
    void firstLoginAssignsInitialRole(Long githubId, String login, UserRole expected) {
        when(userRepository.findByGithubId(githubId)).thenReturn(Optional.empty());
        when(userRepository.save(any())).then(returnsFirstArg());

        assertThat(userService.recordLogin(githubId, login, null, null).getRole()).isEqualTo(expected);
    }

    private void activeSuperAdmins(User... admins) {
        when(userRepository.findByRoleAndStateOrderById(UserRole.SUPER_ADMIN, UserState.ACTIVE))
                .thenReturn(List.of(admins));
        lenient().when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
    }

    private static User user(Long id, UserRole role) {
        User user = new User(id, role);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
