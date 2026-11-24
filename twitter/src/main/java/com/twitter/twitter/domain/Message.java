package com.twitter.twitter.domain;

import com.twitter.twitter.exception.ForbiddenException;
import com.twitter.twitter.exception.NotFoundException;
import java.time.Instant;

public record Message(
        long id,
        String text,
        long authorId,
        Instant createdAt,
        Instant updatedAt
) {

    public void ensureEditableBy(UserDto caller) {
        if (authorId != caller.id()) {
            throw new ForbiddenException("not author");
        }
    }

    public void ensureDeletableBy(UserDto caller) {
        boolean admin = caller.hasAnyRole(RoleName.ADMINISTRATOR);
        if (authorId != caller.id() && !admin) {
            throw new ForbiddenException("Forbidden");
        }
    }

    public static Message requirePresent(java.util.Optional<Message> message) {
        return message.orElseThrow(() -> new NotFoundException("message not found"));
    }
}
