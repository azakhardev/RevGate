package cz.zakharchenkoartem.revgate.services;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonProperty;

import cz.zakharchenkoartem.revgate.configuration.properties.GitHubAppProperties;

/** GitHub API calls made as the app itself, authenticated with the app JWT. */
@Component
public class GitHubAppClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final RestClient restClient;

    public GitHubAppClient(GitHubAppProperties properties) {
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(TIMEOUT).build());
        requestFactory.setReadTimeout(TIMEOUT);
        this.restClient = RestClient.builder()
                .baseUrl(properties.apiUrl())
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader(HttpHeaders.USER_AGENT, "RevGate")
                .build();
    }

    public App getApp(String jwt) {
        return restClient.get().uri("/app")
                .headers(headers -> headers.setBearerAuth(jwt))
                .retrieve()
                .body(App.class);
    }

    public List<Installation> getInstallations(String jwt) {
        return restClient.get().uri("/app/installations?per_page=100")
                .headers(headers -> headers.setBearerAuth(jwt))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    public record App(
            String slug,
            @JsonProperty("client_id") String clientId) {
    }

    public record Installation(
            long id,
            @JsonProperty("suspended_at") String suspendedAt) {
    }
}
