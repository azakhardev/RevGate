package cz.zakharchenkoartem.revgate.exceptions;

public class UnauthenticatedException extends ApiException {

    public UnauthenticatedException() {
        super(ErrorCode.UNAUTHENTICATED);
    }
}
