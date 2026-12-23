package com.twitter.users.domain;

public record Role(long id, String name) {

    public boolean hasName(String expected) {
        return name.equalsIgnoreCase(expected);
    }
}
