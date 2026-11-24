package com.twitter.twitter.service;

import com.twitter.twitter.domain.RoleName;
import com.twitter.twitter.domain.UserDto;
import com.twitter.twitter.exception.ForbiddenException;

public final class AccessPolicy {

    private AccessPolicy() {
    }

    public static UserDto requireProducerOrAdmin(UserDto user) {
        requireAny(user, RoleName.PRODUCER, RoleName.ADMINISTRATOR);
        return user;
    }

    public static UserDto requireSubscriberLike(UserDto user) {
        requireAny(user, RoleName.SUBSCRIBER, RoleName.PRODUCER, RoleName.ADMINISTRATOR);
        return user;
    }

    public static UserDto requireAnyUserRole(UserDto user) {
        requireAny(user, RoleName.GUEST, RoleName.SUBSCRIBER, RoleName.PRODUCER, RoleName.ADMINISTRATOR);
        return user;
    }

    public static void requireAny(UserDto user, String... roles) {
        if (!user.hasAnyRole(roles)) {
            throw new ForbiddenException("Forbidden");
        }
    }
}
