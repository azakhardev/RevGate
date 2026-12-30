package cz.zakharchenkoartem.revgate.controllers;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cz.zakharchenkoartem.revgate.dto.common.PageResponse;
import cz.zakharchenkoartem.revgate.dto.user.UpdateUserRoleRequest;
import cz.zakharchenkoartem.revgate.dto.user.UpdateUserStatusRequest;
import cz.zakharchenkoartem.revgate.dto.user.UserResponse;
import cz.zakharchenkoartem.revgate.dto.user.UserSort;
import cz.zakharchenkoartem.revgate.models.User;
import cz.zakharchenkoartem.revgate.models.UserState;
import cz.zakharchenkoartem.revgate.services.UserService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Lists everyone who has ever logged in, including disabled users unless
     * filtered by state.
     */
    @GetMapping
    public PageResponse<UserResponse> users(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(required = false) UserState state,
            @RequestParam(defaultValue = "LOGIN") UserSort sort,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        PageRequest pageRequest = PageRequest.of(page, size, sort.toSort(direction));
        return PageResponse.from(userService.getUsers(search, state, pageRequest).map(UserResponse::from));
    }

    @PatchMapping("/{id}/role")
    public UserResponse updateUserRole(@PathVariable Long id, @Valid @RequestBody UpdateUserRoleRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal User admin) {
        return UserResponse.from(userService.changeRole(id, request.role(), admin));
    }

    /** Disabling a user also logs them out on all devices. */
    @PatchMapping("/{id}/status")
    public UserResponse updateUserStatus(@PathVariable Long id, @Valid @RequestBody UpdateUserStatusRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal User admin) {
        return UserResponse.from(userService.changeState(id, request.state(), admin));
    }
}
