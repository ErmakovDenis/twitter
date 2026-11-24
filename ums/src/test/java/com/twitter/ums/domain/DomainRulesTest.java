package com.twitter.ums.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.twitter.ums.exception.ValidationException;
import org.junit.jupiter.api.Test;

class DomainRulesTest {

    @Test
    void normalizesEmail() {
        assertEquals("a.pavlov@example.ru", EmailAddress.parse("  A.Pavlov@example.ru ").value());
    }

    @Test
    void rejectsInvalidPhone() {
        assertThrows(ValidationException.class, () -> PhoneNumber.optional("abc"));
    }

    @Test
    void acceptsKnownRoles() {
        assertEquals("producer", RoleName.normalize("PRODUCER"));
    }

    @Test
    void rejectsUnknownRole() {
        assertThrows(ValidationException.class, () -> RoleName.normalize("guest"));
    }
}
