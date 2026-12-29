package cz.zakharchenkoartem.revgate.services;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonProperty;

/** GitHub API calls made as the app itself, authenticated with the app JWT. */
@Component
public class GitHubAppClient {

    private final RestClient restClient;

    public GitHubAppClient(RestClient gitHubRestClient) {
        this.restClient = gitHubRestClient;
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
