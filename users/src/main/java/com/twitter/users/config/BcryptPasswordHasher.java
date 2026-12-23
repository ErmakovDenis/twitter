package com.twitter.users.config;

import com.twitter.users.domain.PasswordHash;
import com.twitter.users.domain.PasswordHasher;
import com.twitter.users.domain.PlainPassword;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BcryptPasswordHasher implements PasswordHasher {

    private final PasswordEncoder encoder;

    public BcryptPasswordHasher(PasswordEncoder encoder) {
        this.encoder = encoder;
    }

    @Override
    public PasswordHash hash(PlainPassword password) {
        return PasswordHash.restore(encoder.encode(password.value()));
    }

    @Override
    public boolean matches(PlainPassword password, PasswordHash hash) {
        return encoder.matches(password.value(), hash.value());
    }
}
