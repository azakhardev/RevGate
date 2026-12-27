package cz.zakharchenkoartem.revgate.services;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import cz.zakharchenkoartem.revgate.configuration.properties.GitHubAppProperties;
import cz.zakharchenkoartem.revgate.dto.github.GitHubAppStatusResponse;
import cz.zakharchenkoartem.revgate.security.GitHubAppJwtProvider;

@Service
public class GitHubAppService {

    private static final Logger log = LoggerFactory.getLogger(GitHubAppService.class);

    // The endpoint is public, so caching keeps visitors from using up the GitHub
    // rate limit
    private static final Duration CACHE_TTL = Duration.ofMinutes(1);

    private final GitHubAppProperties properties;
    private final GitHubAppJwtProvider jwtProvider;
    private final GitHubAppClient client;
    private final List<String> missingVariables;

    private GitHubAppStatusResponse cachedStatus;
    private Instant cachedUntil = Instant.MIN;
    private String lastProblem;

    public GitHubAppService(GitHubAppProperties properties, GitHubAppJwtProvider jwtProvider,
            GitHubAppClient client) {
        this.properties = properties;
        this.jwtProvider = jwtProvider;
        this.client = client;
        this.missingVariables = findMissingVariables(properties);
        if (!missingVariables.isEmpty()) {
            log.warn("GitHub App is not configured, missing: {}", String.join(", ", missingVariables));
        }
    }

    public synchronized GitHubAppStatusResponse getStatus() {
        if (!missingVariables.isEmpty()) {
            return notConfigured();
        }
        if (!Instant.now().isBefore(cachedUntil)) {
            cachedStatus = checkWithGitHub();
            cachedUntil = Instant.now().plus(CACHE_TTL);
        }
        return cachedStatus;
    }

    private GitHubAppStatusResponse checkWithGitHub() {
        try {
            String jwt = jwtProvider.createJwt();
            GitHubAppClient.App app = client.getApp(jwt);
            if (!properties.appSlug().equals(app.slug())) {
                return invalid("GITHUB_APP_SLUG does not match the app");
            }
            if (!properties.clientId().equals(app.clientId())) {
                return invalid("GITHUB_CLIENT_ID does not match the app");
            }
            boolean installed = client.getInstallations(jwt).stream()
                    .anyMatch(installation -> installation.suspendedAt() == null);
            lastProblem = null;
            return new GitHubAppStatusResponse(true, installed, true, properties.appSlug());
        } catch (IOException | InvalidPathException e) {
            return invalid("GITHUB_PRIVATE_KEY_PATH does not point to a readable file");
        } catch (GeneralSecurityException e) {
            return invalid("GITHUB_PRIVATE_KEY_PATH is not a valid RSA private key");
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.NotFound e) {
            return invalid("GitHub rejected GITHUB_APP_ID or the private key");
        } catch (RestClientException e) {
            logOnce("GitHub App could not be verified: " + e.getMessage());
            return new GitHubAppStatusResponse(true, null, false, properties.appSlug());
        }
    }

    private GitHubAppStatusResponse invalid(String problem) {
        logOnce("GitHub App is not configured: " + problem);
        return notConfigured();
    }

    private GitHubAppStatusResponse notConfigured() {
        String slug = StringUtils.hasText(properties.appSlug()) ? properties.appSlug() : null;
        return new GitHubAppStatusResponse(false, null, true, slug);
    }

    // Avoids repeating the same warning on every cache refresh
    private void logOnce(String problem) {
        if (!Objects.equals(problem, lastProblem)) {
            log.warn(problem);
            lastProblem = problem;
        }
    }

    private static List<String> findMissingVariables(GitHubAppProperties properties) {
        List<String> missing = new ArrayList<>();
        addIfBlank(missing, "GITHUB_APP_ID", properties.appId());
        addIfBlank(missing, "GITHUB_APP_SLUG", properties.appSlug());
        addIfBlank(missing, "GITHUB_CLIENT_ID", properties.clientId());
        addIfBlank(missing, "GITHUB_CLIENT_SECRET", properties.clientSecret());
        addIfBlank(missing, "GITHUB_PRIVATE_KEY_PATH", properties.privateKeyPath());
        return missing;
    }

    private static void addIfBlank(List<String> missing, String variable, String value) {
        if (!StringUtils.hasText(value)) {
            missing.add(variable);
        }
    }
}
