package cz.zakharchenkoartem.revgate.exceptions;

import org.springframework.http.HttpStatus;

/** Stable codes the web app maps to translated messages. */
public enum ErrorCode {

    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "Login is required"),
    ACCOUNT_DISABLED(HttpStatus.FORBIDDEN, "This account has been disabled"),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "You do not have permission to do this"),
    LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "GitHub login failed"),
    GITHUB_AUTHORIZATION_REQUIRED(HttpStatus.FORBIDDEN, "GitHub access has expired, log in with GitHub again"),
    GITHUB_UNAVAILABLE(HttpStatus.BAD_GATEWAY, "GitHub could not be reached");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus status() {
        return status;
    }

    public String message() {
        return message;
    }
}
