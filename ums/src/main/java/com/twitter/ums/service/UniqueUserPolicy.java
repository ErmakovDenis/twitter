package com.twitter.ums.service;

import com.twitter.ums.domain.EmailAddress;
import com.twitter.ums.domain.UserRepository;
import com.twitter.ums.exception.ConflictException;

public class UniqueUserPolicy {

    private final UserRepository users;

    public UniqueUserPolicy(UserRepository users) {
        this.users = users;
    }

    public void ensureEmailAvailable(EmailAddress email) {
        ensureEmailAvailable(email, null);
    }

    public void ensureEmailAvailable(EmailAddress email, Long currentUserId) {
        users.findByEmail(email)
                .filter(user -> currentUserId == null || user.id() != currentUserId)
                .ifPresent(user -> {
                    throw new ConflictException("email already exists");
                });
    }
}
