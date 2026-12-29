package cz.zakharchenkoartem.revgate.exceptions;

/** The user's GitHub token is missing, unreadable, or no longer accepted by GitHub. */
public class GitHubAuthorizationRequiredException extends ApiException {

    public GitHubAuthorizationRequiredException() {
        super(ErrorCode.GITHUB_AUTHORIZATION_REQUIRED);
    }
}
