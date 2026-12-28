package cz.zakharchenkoartem.revgate.exceptions;

public class AccountDisabledException extends ApiException {

    public AccountDisabledException() {
        super(ErrorCode.ACCOUNT_DISABLED);
    }
}
