package com.twitter.users.web;

import com.twitter.users.contracts.ApiResponse;
import com.twitter.users.contracts.AssignRoleRequest;
import com.twitter.users.contracts.LoginRequest;
import com.twitter.users.contracts.LoginResponse;
import com.twitter.users.contracts.MessageResponse;
import com.twitter.users.contracts.PatchUserRequest;
import com.twitter.users.contracts.RegisterRequest;
import com.twitter.users.contracts.RoleAssignmentResponse;
import com.twitter.users.contracts.RoleResponse;
import com.twitter.users.contracts.UpdateUserRequest;
import com.twitter.users.contracts.UserBriefResponse;
import com.twitter.users.contracts.UserCreatedResponse;
import com.twitter.users.contracts.UserListItem;
import com.twitter.users.contracts.UserProfileResponse;
import com.twitter.users.service.UserService;
import java.util.List;
import org.springframework.http.HttpHeaders;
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

    @PostMapping("/logout")
    public ApiResponse<MessageResponse> logout(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization
    ) {
        return ApiResponse.ok(userService.logout(authorization));
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> me(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization
    ) {
        return ApiResponse.ok(userService.me(authorization));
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
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody AssignRoleRequest request
    ) {
        return ApiResponse.ok(userService.assignRole(
                validator.validateUserId(userId),
                validator.validateRole(request),
                authorization
        ));
    }

    @DeleteMapping("/users/{userId}/roles/{role}")
    public ApiResponse<RoleAssignmentResponse> removeRole(
            @PathVariable long userId,
            @PathVariable String role,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization
    ) {
        return ApiResponse.ok(userService.removeRole(
                validator.validateUserId(userId),
                validator.validateRoleName(role),
                authorization
        ));
    }
}
