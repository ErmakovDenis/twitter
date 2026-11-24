package com.twitter.ums.domain;

import java.util.List;

public record ProfileReplacement(
        PersonName firstname,
        PersonName lastname,
        EmailAddress email,
        PhoneNumber phoneNumber,
        List<String> roleNames
) {
}
