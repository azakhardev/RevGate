package cz.zakharchenkoartem.revgate.dto.user;

import cz.zakharchenkoartem.revgate.models.UserState;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(@NotNull UserState state) {
}
