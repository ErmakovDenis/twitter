package com.twitter.ums.contracts;

import com.twitter.ums.domain.Role;
import com.twitter.ums.domain.Session;
import com.twitter.ums.domain.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static RoleResponse toRole(Role role) {
        return new RoleResponse(role.id(), role.name());
    }

    public static SessionResponse toSession(Session session) {
        return new SessionResponse(
                session.id(),
                session.userId(),
                session.createdAt(),
                session.expiresAt(),
                session.active()
        );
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

    public static UserProfileResponse toProfile(User user, Session lastSession) {
        return new UserProfileResponse(
                user.id(),
                user.firstname().value(),
                user.lastname().value(),
                user.email().value(),
                user.phoneNumber().value(),
                user.roleNames(),
                user.createdAt(),
                user.updatedAt(),
                lastSession == null ? null : toSession(lastSession)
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
