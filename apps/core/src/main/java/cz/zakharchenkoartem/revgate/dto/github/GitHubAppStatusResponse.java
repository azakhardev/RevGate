package cz.zakharchenkoartem.revgate.dto.github;

/**
 * @param configured      credentials are set and, if GitHub was reachable, accepted by it
 * @param installed       at least one active installation exists; null when unknown
 * @param githubAvailable false when GitHub could not be reached to verify the credentials
 */
public record GitHubAppStatusResponse(
        boolean configured,
        Boolean installed,
        boolean githubAvailable,
        String appSlug) {
}
