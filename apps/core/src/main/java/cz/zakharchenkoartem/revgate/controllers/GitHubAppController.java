package cz.zakharchenkoartem.revgate.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import cz.zakharchenkoartem.revgate.dto.github.GitHubAppStatusResponse;
import cz.zakharchenkoartem.revgate.services.GitHubAppService;

@RestController
public class GitHubAppController {

    private final GitHubAppService gitHubAppService;

    public GitHubAppController(GitHubAppService gitHubAppService) {
        this.gitHubAppService = gitHubAppService;
    }

    @GetMapping("/api/github-app/status")
    public GitHubAppStatusResponse gitHubAppStatus() {
        return gitHubAppService.getStatus();
    }
}
