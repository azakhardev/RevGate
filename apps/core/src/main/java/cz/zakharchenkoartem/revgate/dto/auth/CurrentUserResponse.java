package cz.zakharchenkoartem.revgate.dto.auth;

import cz.zakharchenkoartem.revgate.models.User;
import cz.zakharchenkoartem.revgate.models.UserRole;

public record CurrentUserResponse(
        Long id,
        String login,
        String avatarUrl,
        String email,
        UserRole role) {

    public static CurrentUserResponse from(User user) {
        return new CurrentUserResponse(user.getId(), user.getLogin(), user.getAvatarUrl(), user.getEmail(),
                user.getRole());
    }
}
