package com.twitter.users.domain;

import com.twitter.users.exception.ValidationException;

public final class PositiveId {

    private PositiveId() {
    }

    public static long require(long value) {
        if (value <= 0) {
            throw new ValidationException("некорректный идентификатор");
        }
        return value;
    }
}
