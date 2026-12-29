package cz.zakharchenkoartem.revgate.services;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import cz.zakharchenkoartem.revgate.dto.github.GitHubRepositoriesResponse;
import cz.zakharchenkoartem.revgate.dto.github.GitHubRepositoryResponse;
import cz.zakharchenkoartem.revgate.dto.github.InstallationStatus;
import cz.zakharchenkoartem.revgate.exceptions.GitHubAuthorizationRequiredException;
import cz.zakharchenkoartem.revgate.exceptions.GitHubUnavailableException;

@Service
public class GitHubRepositoryService {

    private final GitHubTokenService tokenService;
    private final GitHubUserClient client;
    private final GitHubAppService appService;

    public GitHubRepositoryService(GitHubTokenService tokenService, GitHubUserClient client,
            GitHubAppService appService) {
        this.tokenService = tokenService;
        this.client = client;
        this.appService = appService;
    }

    /** Lists repositories where the app is installed and that the user can access on GitHub. */
    public GitHubRepositoriesResponse getRepositories(Long userId) {
        List<GitHubRepositoryResponse> repositories = fetchRepositories(tokenService.getAccessToken(userId));
        // GitHub returns an empty list in both cases, so only the app itself can tell them apart
        boolean notInstalled = repositories.isEmpty() && Boolean.FALSE.equals(appService.getStatus().installed());
        return new GitHubRepositoriesResponse(
                notInstalled ? InstallationStatus.GITHUB_APP_NOT_INSTALLED : InstallationStatus.INSTALLED,
                repositories);
    }

    private List<GitHubRepositoryResponse> fetchRepositories(String accessToken) {
        try {
            return client.getInstallations(accessToken).stream()
                    .filter(installation -> installation.suspendedAt() == null)
                    .flatMap(installation -> client.getRepositories(accessToken, installation.id()).stream())
                    .map(GitHubRepositoryResponse::from)
                    .sorted(Comparator.comparing(GitHubRepositoryResponse::owner, String.CASE_INSENSITIVE_ORDER)
                            .thenComparing(GitHubRepositoryResponse::name, String.CASE_INSENSITIVE_ORDER))
                    .toList();
        } catch (HttpClientErrorException.Unauthorized e) {
            // The user revoked the authorization in their GitHub settings
            throw new GitHubAuthorizationRequiredException();
        } catch (RestClientException e) {
            throw new GitHubUnavailableException(e);
        }
    }
}
