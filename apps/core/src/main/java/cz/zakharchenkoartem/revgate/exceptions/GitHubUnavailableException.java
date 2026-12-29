package cz.zakharchenkoartem.revgate.exceptions;

public class GitHubUnavailableException extends ApiException {

    public GitHubUnavailableException(Throwable cause) {
        super(ErrorCode.GITHUB_UNAVAILABLE);
        initCause(cause);
    }
}
