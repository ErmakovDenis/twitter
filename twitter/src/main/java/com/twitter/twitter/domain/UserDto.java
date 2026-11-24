package com.twitter.twitter.domain;

import java.util.List;

public record UserDto(long id, String firstname, String lastname, List<String> roles) {

    public boolean hasAnyRole(String... expected) {
        for (String role : expected) {
            if (roles.stream().anyMatch(assigned -> assigned.equalsIgnoreCase(role))) {
                return true;
            }
        }
        return false;
    }

    public String displayName() {
        return firstname + " " + lastname;
    }
}
