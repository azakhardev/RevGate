package cz.zakharchenkoartem.revgate.services;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonProperty;

import cz.zakharchenkoartem.revgate.configuration.properties.GitHubAppProperties;

/** GitHub API calls made on behalf of a user, authenticated with the user's token. */
@Component
public class GitHubUserClient {

    private static final int PAGE_SIZE = 100;

    private final RestClient restClient;
    private final GitHubAppProperties properties;

    public GitHubUserClient(RestClient gitHubRestClient, GitHubAppProperties properties) {
        this.restClient = gitHubRestClient;
        this.properties = properties;
    }

    /** Installations of this app the user can access; one account has at most one. */
    public List<GitHubAppClient.Installation> getInstallations(String accessToken) {
        return restClient.get().uri("/user/installations?per_page={size}", PAGE_SIZE)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .body(InstallationsPage.class)
                .installations();
    }

    /** Repositories that both the installation and the user can access. */
    public List<Repository> getRepositories(String accessToken, long installationId) {
        List<Repository> repositories = new ArrayList<>();
        List<Repository> page;
        int pageNumber = 1;
        do {
            page = restClient.get()
                    .uri("/user/installations/{id}/repositories?per_page={size}&page={page}",
                            installationId, PAGE_SIZE, pageNumber++)
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(RepositoriesPage.class)
                    .repositories();
            repositories.addAll(page);
        } while (page.size() == PAGE_SIZE);
        return repositories;
    }

    /** GitHub reports a rejected refresh token as status 200 with only {@code error} set. */
    public RefreshedToken refreshToken(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", properties.clientId());
        form.add("client_secret", properties.clientSecret());
        form.add("grant_type", "refresh_token");
        form.add("refresh_token", refreshToken);
        return restClient.post().uri(URI.create(properties.webUrl() + "/login/oauth/access_token"))
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(RefreshedToken.class);
    }

    public record Repository(
            long id,
            String name,
            Owner owner,
            String visibility,
            @JsonProperty("default_branch") String defaultBranch,
            @JsonProperty("html_url") String htmlUrl) {
    }

    public record Owner(String login) {
    }

    public record RefreshedToken(
            @JsonProperty("access_token") String accessToken,
            @JsonProperty("expires_in") Long expiresIn,
            @JsonProperty("refresh_token") String refreshToken,
            String error) {

        @Override
        public String toString() {
            return "RefreshedToken[error=" + error + "]";
        }
    }

    private record InstallationsPage(List<GitHubAppClient.Installation> installations) {
    }

    private record RepositoriesPage(List<Repository> repositories) {
    }
}
