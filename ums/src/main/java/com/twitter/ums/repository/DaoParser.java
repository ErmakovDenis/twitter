package com.twitter.ums.repository;

import com.twitter.ums.domain.EmailAddress;
import com.twitter.ums.domain.PasswordHash;
import com.twitter.ums.domain.PersonName;
import com.twitter.ums.domain.PhoneNumber;
import com.twitter.ums.domain.Role;
import com.twitter.ums.domain.Session;
import com.twitter.ums.domain.User;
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

    public Session parseSession(ResultSet rs) throws SQLException {
        return new Session(
                rs.getLong("id"),
                rs.getLong("user_id"),
                instant(rs.getTimestamp("created_at")),
                instant(rs.getTimestamp("expires_at")),
                instant(rs.getTimestamp("closed_at")),
                rs.getBoolean("active")
        );
    }

    private static Instant instant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
