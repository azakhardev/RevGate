package cz.zakharchenkoartem.revgate.dto.github;

import cz.zakharchenkoartem.revgate.services.GitHubUserClient;

/**
 * @param id         GitHub's repository ID, which survives renames and transfers
 * @param visibility "public", "private" or "internal"
 */
public record GitHubRepositoryResponse(
        long id,
        String owner,
        String name,
        String visibility,
        String defaultBranch,
        String url) {

    public static GitHubRepositoryResponse from(GitHubUserClient.Repository repository) {
        return new GitHubRepositoryResponse(repository.id(), repository.owner().login(), repository.name(),
                repository.visibility(), repository.defaultBranch(), repository.htmlUrl());
    }
}
