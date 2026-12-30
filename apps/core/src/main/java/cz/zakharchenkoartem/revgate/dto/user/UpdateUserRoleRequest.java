package cz.zakharchenkoartem.revgate.dto.user;

import cz.zakharchenkoartem.revgate.models.UserRole;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(@NotNull UserRole role) {
}
