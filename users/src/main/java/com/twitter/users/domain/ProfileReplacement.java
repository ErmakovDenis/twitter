package com.twitter.users.domain;

import java.util.List;

public record ProfileReplacement(
        PersonName firstname,
        PersonName lastname,
        EmailAddress email,
        PhoneNumber phoneNumber,
        List<String> roleNames
) {
}
