package cz.zakharchenkoartem.revgate.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import cz.zakharchenkoartem.revgate.dto.github.GitHubRepositoriesResponse;
import cz.zakharchenkoartem.revgate.models.User;
import cz.zakharchenkoartem.revgate.services.GitHubRepositoryService;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
public class GitHubRepositoryController {

    private final GitHubRepositoryService repositoryService;

    public GitHubRepositoryController(GitHubRepositoryService repositoryService) {
        this.repositoryService = repositoryService;
    }

    /** Lists repositories directly from GitHub; none of them has to exist in the database. */
    @GetMapping("/api/github/repos")
    public GitHubRepositoriesResponse gitHubRepositories(
            @Parameter(hidden = true) @AuthenticationPrincipal User user) {
        return repositoryService.getRepositories(user.getId());
    }
}
