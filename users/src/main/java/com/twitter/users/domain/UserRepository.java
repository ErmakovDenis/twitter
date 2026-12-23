package com.twitter.users.domain;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository {

    long insert(NewUser user);

    Optional<User> findUser(long id);

    Optional<User> findByEmail(EmailAddress email);

    List<User> findUsers();

    List<User> findByIds(Collection<Long> ids);

    void updateProfile(User user);

    void updateEmail(User user);

    void updateNames(User user);

    void updatePhone(User user);

    void delete(long id);
}
