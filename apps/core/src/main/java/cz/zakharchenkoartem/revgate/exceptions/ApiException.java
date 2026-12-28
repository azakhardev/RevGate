package cz.zakharchenkoartem.revgate.exceptions;

/** Base for errors that are reported to the client with a stable code. */
public abstract class ApiException extends RuntimeException {

    private final ErrorCode code;

    protected ApiException(ErrorCode code) {
        super(code.message());
        this.code = code;
    }

    public ErrorCode getCode() {
        return code;
    }
}
