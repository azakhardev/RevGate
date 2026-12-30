package cz.zakharchenkoartem.revgate.dto.user;

import org.springframework.data.domain.Sort;

/** Columns the user list can be sorted by. */
public enum UserSort {

    LOGIN("login"),
    ROLE("role"), // Alphabetical order happens to match the rank: SUPER_ADMIN, TEAM_ADMIN, USER
    LAST_LOGIN("lastLoginAt");

    private final String property;

    UserSort(String property) {
        this.property = property;
    }

    /** Equal values are ordered by login and ID, so a user cannot appear on two pages. */
    public Sort toSort(Sort.Direction direction) {
        Sort byLogin = Sort.by(new Sort.Order(this == LOGIN ? direction : Sort.Direction.ASC, "login").ignoreCase())
                .and(Sort.by("id"));
        return this == LOGIN ? byLogin : Sort.by(direction, property).and(byLogin);
    }
}
