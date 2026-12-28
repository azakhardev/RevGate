package cz.zakharchenkoartem.revgate.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.util.StringUtils;

import cz.zakharchenkoartem.revgate.configuration.properties.GitHubAppProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class OAuthClientConfig {

    private static final String GITHUB = "github";

    // Not configured through spring.security.oauth2.*, because core must start without credentials
    @Bean
    public ClientRegistrationRepository clientRegistrationRepository(GitHubAppProperties properties) {
        ClientRegistration github = StringUtils.hasText(properties.clientId())
                && StringUtils.hasText(properties.clientSecret()) ? githubRegistration(properties) : null;
        return registrationId -> GITHUB.equals(registrationId) ? github : null;
    }

    // Discards the user's GitHub token after login; the default would keep it in memory
    @Bean
    public OAuth2AuthorizedClientRepository authorizedClientRepository() {
        return new OAuth2AuthorizedClientRepository() {
            @Override
            public <T extends OAuth2AuthorizedClient> T loadAuthorizedClient(String clientRegistrationId,
                    Authentication principal, HttpServletRequest request) {
                return null;
            }

            @Override
            public void saveAuthorizedClient(OAuth2AuthorizedClient authorizedClient, Authentication principal,
                    HttpServletRequest request, HttpServletResponse response) {
            }

            @Override
            public void removeAuthorizedClient(String clientRegistrationId, Authentication principal,
                    HttpServletRequest request, HttpServletResponse response) {
            }
        };
    }

    private static ClientRegistration githubRegistration(GitHubAppProperties properties) {
        return ClientRegistration.withRegistrationId(GITHUB)
                .clientName("GitHub")
                .clientId(properties.clientId())
                .clientSecret(properties.clientSecret())
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .authorizationUri(properties.webUrl() + "/login/oauth/authorize")
                .tokenUri(properties.webUrl() + "/login/oauth/access_token")
                .userInfoUri(properties.apiUrl() + "/user")
                .userNameAttributeName("id")
                .build();
    }
}
