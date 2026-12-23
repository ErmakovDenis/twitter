package com.twitter.users.service;

import com.twitter.users.domain.EmailAddress;
import com.twitter.users.domain.UserRepository;
import com.twitter.users.exception.ConflictException;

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
