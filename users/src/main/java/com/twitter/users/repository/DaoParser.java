package com.twitter.users.repository;

import com.twitter.users.domain.EmailAddress;
import com.twitter.users.domain.PasswordHash;
import com.twitter.users.domain.PersonName;
import com.twitter.users.domain.PhoneNumber;
import com.twitter.users.domain.Role;
import com.twitter.users.domain.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DaoParser {

    public User parseUser(ResultSet rs) throws SQLException {
        return User.restore(
                rs.getLong("id"),
                PersonName.restore(rs.getString("firstname")),
                PersonName.restore(rs.getString("lastname")),
                EmailAddress.restore(rs.getString("email")),
                PhoneNumber.restore(rs.getString("phone_number")),
                PasswordHash.restore(rs.getString("password")),
                instant(rs.getTimestamp("created_at")),
                instant(rs.getTimestamp("updated_at")),
                List.of()
        );
    }

    public Role parseRole(ResultSet rs) throws SQLException {
        return new Role(rs.getLong("id"), rs.getString("name"));
    }

    private static Instant instant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
