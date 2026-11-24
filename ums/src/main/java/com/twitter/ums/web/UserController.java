package com.twitter.ums.web;

import com.twitter.ums.contracts.ApiResponse;
import com.twitter.ums.contracts.AssignRoleRequest;
import com.twitter.ums.contracts.LoginRequest;
import com.twitter.ums.contracts.LoginResponse;
import com.twitter.ums.contracts.MessageResponse;
import com.twitter.ums.contracts.PatchUserRequest;
import com.twitter.ums.contracts.RegisterRequest;
import com.twitter.ums.contracts.RoleAssignmentResponse;
import com.twitter.ums.contracts.RoleResponse;
import com.twitter.ums.contracts.SessionResponse;
import com.twitter.ums.contracts.UpdateUserRequest;
import com.twitter.ums.contracts.UserBriefResponse;
import com.twitter.ums.contracts.UserCreatedResponse;
import com.twitter.ums.contracts.UserListItem;
import com.twitter.ums.contracts.UserProfileResponse;
import com.twitter.ums.service.UserService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class UserController {

    public static final String SESSION_HEADER = "X-Session-Id";

    private final RequestValidator validator;
    private final UserService userService;

    public UserController(RequestValidator validator, UserService userService) {
        this.validator = validator;
        this.userService = userService;
    }

    @PostMapping(value = "/users", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<UserCreatedResponse> register(@RequestBody RegisterRequest request) {
        return ApiResponse.created(userService.register(validator.validateRegister(request)));
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        return ApiResponse.ok(userService.login(validator.validateLogin(request)));
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ApiResponse<MessageResponse> logout(@PathVariable long sessionId) {
        return ApiResponse.ok(userService.logout(validator.validateUserId(sessionId)));
    }

    @GetMapping("/roles")
    public ApiResponse<List<RoleResponse>> roles() {
        return ApiResponse.ok(userService.listRoles());
    }

    @GetMapping("/users")
    public ApiResponse<?> users(@RequestParam(value = "ids", required = false) String ids) {
        if (ids != null) {
            List<UserBriefResponse> briefs = userService.profiles(validator.validateIds(ids));
            return ApiResponse.ok(briefs);
        }
        List<UserListItem> list = userService.listUsers();
        return ApiResponse.ok(list);
    }

    @GetMapping("/users/{userId}")
    public ApiResponse<UserProfileResponse> user(@PathVariable long userId) {
        return ApiResponse.ok(userService.getUser(validator.validateUserId(userId)));
    }

    @GetMapping("/sessions/{sessionId}")
    public ApiResponse<SessionResponse> session(@PathVariable long sessionId) {
        return ApiResponse.ok(userService.getSession(validator.validateUserId(sessionId)));
    }

    @GetMapping("/sessions/{sessionId}/user")
    public ApiResponse<UserProfileResponse> userBySession(@PathVariable long sessionId) {
        return ApiResponse.ok(userService.userBySession(validator.validateUserId(sessionId)));
    }

    @PutMapping(value = "/users/{userId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<UserProfileResponse> update(
            @PathVariable long userId,
            @RequestBody UpdateUserRequest request
    ) {
        return ApiResponse.ok(userService.update(validator.validateUserId(userId), validator.validateUpdate(request)));
    }

    @PatchMapping(value = "/users/{userId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<UserProfileResponse> patch(
            @PathVariable long userId,
            @RequestBody PatchUserRequest request
    ) {
        return ApiResponse.ok(userService.patch(validator.validateUserId(userId), validator.validatePatch(request)));
    }

    @DeleteMapping("/users/{userId}")
    public ApiResponse<MessageResponse> delete(@PathVariable long userId) {
        return ApiResponse.ok(userService.delete(validator.validateUserId(userId)));
    }

    @PostMapping(value = "/users/{userId}/roles", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<RoleAssignmentResponse> assignRole(
            @PathVariable long userId,
            @RequestHeader(value = SESSION_HEADER, required = false) String sessionId,
            @RequestBody AssignRoleRequest request
    ) {
        return ApiResponse.ok(userService.assignRole(
                validator.validateUserId(userId),
                validator.validateRole(request),
                validator.requireSessionId(sessionId)
        ));
    }

    @GetMapping("/users/{userId}/sessions/last")
    public ApiResponse<SessionResponse> lastSession(@PathVariable long userId) {
        return ApiResponse.ok(userService.lastSession(validator.validateUserId(userId)));
    }
}
