package cz.zakharchenkoartem.revgate.dto.github;

import java.util.List;

/**
 * @param installationStatus tells an app that is not installed anywhere from a user without access
 * @param repositories       repositories where the app is installed and that the user can access
 */
public record GitHubRepositoriesResponse(
        InstallationStatus installationStatus,
        List<GitHubRepositoryResponse> repositories) {
}
