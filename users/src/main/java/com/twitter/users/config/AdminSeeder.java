package com.twitter.users.config;

import com.twitter.users.domain.EmailAddress;
import com.twitter.users.domain.NewUser;
import com.twitter.users.domain.PasswordHasher;
import com.twitter.users.domain.PersonName;
import com.twitter.users.domain.PhoneNumber;
import com.twitter.users.domain.PlainPassword;
import com.twitter.users.domain.RoleName;
import com.twitter.users.domain.RoleRepository;
import com.twitter.users.domain.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final AppProperties properties;
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordHasher passwords;

    public AdminSeeder(
            AppProperties properties,
            UserRepository users,
            RoleRepository roles,
            PasswordHasher passwords
    ) {
        this.properties = properties;
        this.users = users;
        this.roles = roles;
        this.passwords = passwords;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        EmailAddress email = EmailAddress.parse(properties.getAdmin().getEmail());
        if (users.findByEmail(email).isPresent()) {
            return;
        }
        long id = users.insert(new NewUser(
                PersonName.parse(properties.getAdmin().getFirstname()),
                PersonName.parse(properties.getAdmin().getLastname()),
                email,
                PhoneNumber.none(),
                passwords.hash(PlainPassword.parse(properties.getAdmin().getPassword()))
        ));
        roles.assign(id, roles.findByName(RoleName.ADMINISTRATOR).orElseThrow());
        roles.assign(id, roles.findByName(RoleName.PRODUCER).orElseThrow());
        log.info("Seeded administrator {}", email.value());
    }
}
