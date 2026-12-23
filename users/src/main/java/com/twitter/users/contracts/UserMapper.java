package com.twitter.users.contracts;

import com.twitter.users.domain.Role;
import com.twitter.users.domain.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static RoleResponse toRole(Role role) {
        return new RoleResponse(role.id(), role.name());
    }

    public static UserCreatedResponse toCreated(User user) {
        return new UserCreatedResponse(
                user.id(),
                user.firstname().value(),
                user.lastname().value(),
                user.email().value(),
                user.roleNames()
        );
    }

    public static UserProfileResponse toProfile(User user) {
        return new UserProfileResponse(
                user.id(),
                user.firstname().value(),
                user.lastname().value(),
                user.email().value(),
                user.phoneNumber().value(),
                user.roleNames(),
                user.createdAt(),
                user.updatedAt()
        );
    }

    public static UserListItem toListItem(User user) {
        return new UserListItem(
                user.id(),
                user.firstname().value(),
                user.lastname().value(),
                user.email().value(),
                user.roleNames()
        );
    }

    public static UserBriefResponse toBrief(User user) {
        return new UserBriefResponse(user.id(), user.firstname().value(), user.lastname().value());
    }
}
