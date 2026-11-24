package com.twitter.twitter.domain;

public record UserBrief(long id, String firstname, String lastname) {

    public String displayName() {
        return firstname + " " + lastname;
    }
}
