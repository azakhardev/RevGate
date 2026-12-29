package cz.zakharchenkoartem.revgate.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.util.StringUtils;

import cz.zakharchenkoartem.revgate.configuration.properties.GitHubAppProperties;

@Configuration
public class OAuthClientConfig {

    public static final String GITHUB = "github";

    // Not configured through spring.security.oauth2.*, because core must start without credentials
    @Bean
    public ClientRegistrationRepository clientRegistrationRepository(GitHubAppProperties properties) {
        ClientRegistration github = StringUtils.hasText(properties.clientId())
                && StringUtils.hasText(properties.clientSecret()) ? githubRegistration(properties) : null;
        return registrationId -> GITHUB.equals(registrationId) ? github : null;
    }

    // Keeps the user's GitHub token in the short-lived OAuth session until OAuthLoginHandler stores it
    @Bean
    public OAuth2AuthorizedClientRepository authorizedClientRepository() {
        return new HttpSessionOAuth2AuthorizedClientRepository();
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
