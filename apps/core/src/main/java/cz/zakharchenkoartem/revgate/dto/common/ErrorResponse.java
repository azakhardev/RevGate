package cz.zakharchenkoartem.revgate.dto.common;

import cz.zakharchenkoartem.revgate.exceptions.ErrorCode;

public record ErrorResponse(
        ErrorCode code,
        String message) {
}
