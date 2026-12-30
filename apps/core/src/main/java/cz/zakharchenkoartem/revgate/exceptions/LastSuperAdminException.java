package cz.zakharchenkoartem.revgate.exceptions;

/** The change would leave the instance without an active super admin. */
public class LastSuperAdminException extends ApiException {

    public LastSuperAdminException() {
        super(ErrorCode.LAST_SUPER_ADMIN);
    }
}
