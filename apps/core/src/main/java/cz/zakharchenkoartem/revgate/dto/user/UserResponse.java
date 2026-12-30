package cz.zakharchenkoartem.revgate.dto.user;

import java.time.Instant;

import cz.zakharchenkoartem.revgate.models.User;
import cz.zakharchenkoartem.revgate.models.UserRole;
import cz.zakharchenkoartem.revgate.models.UserState;

public record UserResponse(
        Long id,
        String login,
        String avatarUrl,
        UserRole role,
        UserState state,
        Instant lastLoginAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getLogin(), user.getAvatarUrl(), user.getRole(), user.getState(),
                user.getLastLoginAt());
    }
}
