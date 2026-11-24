package com.twitter.ums.domain;

public record ProfilePatch(
        EmailAddress email,
        PersonName firstname,
        PersonName lastname,
        PhoneNumber phoneNumber,
        boolean emailSpecified,
        boolean firstnameSpecified,
        boolean lastnameSpecified,
        boolean phoneSpecified
) {
}
