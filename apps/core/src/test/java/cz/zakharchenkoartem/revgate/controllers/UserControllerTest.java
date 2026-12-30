package cz.zakharchenkoartem.revgate.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import cz.zakharchenkoartem.revgate.models.User;
import cz.zakharchenkoartem.revgate.models.UserRole;
import cz.zakharchenkoartem.revgate.models.UserState;
import cz.zakharchenkoartem.revgate.repositories.GitHubTokenRepository;
import cz.zakharchenkoartem.revgate.repositories.UserRepository;
import cz.zakharchenkoartem.revgate.security.SessionCookieService;
import jakarta.servlet.http.Cookie;

/** Checks access rules through the real security filters and a real session cookie. */
@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SessionCookieService sessionCookieService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private GitHubTokenRepository gitHubTokenRepository;

    @Test
    void anonymousUserHasToLogIn() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @ParameterizedTest
    @EnumSource(names = { "TEAM_ADMIN", "USER" })
    void onlySuperAdminCanManageUsers(UserRole role) throws Exception {
        Cookie session = logIn(role, UserState.ACTIVE);

        for (MockHttpServletRequestBuilder request : List.of(
                get("/api/users"),
                change("/api/users/1/role", "{\"role\": \"SUPER_ADMIN\"}"),
                change("/api/users/1/status", "{\"state\": \"ACTIVE\"}"))) {
            mockMvc.perform(request.cookie(session))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
        }
    }

    @Test
    void superAdminListsUsers() throws Exception {
        Cookie session = logIn(UserRole.SUPER_ADMIN, UserState.ACTIVE);
        when(userRepository.findByLoginContainingIgnoreCaseAndStateIn(any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(new User(2L, UserRole.USER))));

        mockMvc.perform(get("/api/users").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].role").value("USER"))
                .andExpect(jsonPath("$.totalEntries").value(1));
    }

    @Test
    void disabledSuperAdminIsRejected() throws Exception {
        Cookie session = logIn(UserRole.SUPER_ADMIN, UserState.DISABLED);

        mockMvc.perform(get("/api/users").cookie(session))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCOUNT_DISABLED"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "{\"role\": \"ROOT\"}", "{}" })
    void invalidRoleIsRejected(String body) throws Exception {
        Cookie session = logIn(UserRole.SUPER_ADMIN, UserState.ACTIVE);

        mockMvc.perform(change("/api/users/1/role", body).cookie(session))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    private Cookie logIn(UserRole role, UserState state) {
        User user = new User(1L, role);
        user.changeState(state);
        ReflectionTestUtils.setField(user, "id", 1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        MockHttpServletResponse response = new MockHttpServletResponse();
        sessionCookieService.issue(response, user);
        return response.getCookie(SessionCookieService.COOKIE_NAME);
    }

    private static MockHttpServletRequestBuilder change(String url, String body) {
        return patch(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .cookie(new Cookie("XSRF-TOKEN", "token"))
                .header("X-XSRF-TOKEN", "token");
    }
}
