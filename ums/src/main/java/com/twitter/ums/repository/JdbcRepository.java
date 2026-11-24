package com.twitter.ums.repository;

import com.twitter.ums.domain.EmailAddress;
import com.twitter.ums.domain.NewUser;
import com.twitter.ums.domain.Role;
import com.twitter.ums.domain.RoleRepository;
import com.twitter.ums.domain.Session;
import com.twitter.ums.domain.SessionRepository;
import com.twitter.ums.domain.User;
import com.twitter.ums.domain.UserRepository;
import com.twitter.ums.exception.ConflictException;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcRepository implements UserRepository, RoleRepository, SessionRepository {

    private static final String USER_COLUMNS =
            "id, firstname, lastname, email, phone_number, password, created_at, updated_at";

    private final JdbcTemplate jdbc;
    private final DaoParser parser;

    public JdbcRepository(JdbcTemplate jdbc, DaoParser parser) {
        this.jdbc = jdbc;
        this.parser = parser;
    }

    @Override
    public long insert(NewUser user) {
        KeyHolder keys = new GeneratedKeyHolder();
        try {
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        """
                        INSERT INTO users (firstname, lastname, email, phone_number, password)
                        VALUES (?, ?, ?, ?, ?)
                        """,
                        new String[]{"id"}
                );
                statement.setString(1, user.firstname().value());
                statement.setString(2, user.lastname().value());
                statement.setString(3, user.email().value());
                statement.setString(4, user.phoneNumber().value());
                statement.setString(5, user.passwordHash().value());
                return statement;
            }, keys);
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("email already exists");
        }
        Number key = keys.getKey();
        if (key == null) {
            throw new IllegalStateException("user id was not generated");
        }
        return key.longValue();
    }

    @Override
    public Optional<User> findUser(long id) {
        return queryUser("SELECT " + USER_COLUMNS + " FROM users WHERE id = ?", id);
    }

    @Override
    public Optional<User> findByEmail(EmailAddress email) {
        return queryUser("SELECT " + USER_COLUMNS + " FROM users WHERE LOWER(email) = ?", email.value());
    }

    @Override
    public List<User> findUsers() {
        return jdbc.query(
                "SELECT " + USER_COLUMNS + " FROM users ORDER BY id",
                (rs, rowNum) -> parser.parseUser(rs)
        );
    }

    @Override
    public List<User> findByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        String placeholders = String.join(",", ids.stream().map(id -> "?").toList());
        return jdbc.query(
                "SELECT " + USER_COLUMNS + " FROM users WHERE id IN (" + placeholders + ") ORDER BY id",
                (rs, rowNum) -> parser.parseUser(rs),
                ids.toArray()
        );
    }

    @Override
    public void updateProfile(User user) {
        try {
            jdbc.update(
                    """
                    UPDATE users
                    SET firstname = ?, lastname = ?, email = ?, phone_number = ?, updated_at = CURRENT_TIMESTAMP
                    WHERE id = ?
                    """,
                    user.firstname().value(),
                    user.lastname().value(),
                    user.email().value(),
                    user.phoneNumber().value(),
                    user.id()
            );
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("email already exists");
        }
    }

    @Override
    public void updateEmail(User user) {
        try {
            jdbc.update(
                    "UPDATE users SET email = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                    user.email().value(),
                    user.id()
            );
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("email already exists");
        }
    }

    @Override
    public void updateNames(User user) {
        jdbc.update(
                """
                UPDATE users
                SET firstname = ?, lastname = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """,
                user.firstname().value(),
                user.lastname().value(),
                user.id()
        );
    }

    @Override
    public void updatePhone(User user) {
        jdbc.update(
                "UPDATE users SET phone_number = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                user.phoneNumber().value(),
                user.id()
        );
    }

    @Override
    public void delete(long id) {
        jdbc.update("DELETE FROM users WHERE id = ?", id);
    }

    @Override
    public List<Role> findRoles() {
        return jdbc.query(
                "SELECT id, name FROM roles ORDER BY id",
                (rs, rowNum) -> parser.parseRole(rs)
        );
    }

    @Override
    public Optional<Role> findByName(String name) {
        List<Role> found = jdbc.query(
                "SELECT id, name FROM roles WHERE name = ?",
                (rs, rowNum) -> parser.parseRole(rs),
                name
        );
        return found.stream().findFirst();
    }

    @Override
    public List<Role> findByUserId(long userId) {
        return jdbc.query(
                """
                SELECT r.id, r.name
                FROM roles r
                JOIN user_role ur ON ur.role_id = r.id
                WHERE ur.user_id = ?
                ORDER BY r.id
                """,
                (rs, rowNum) -> parser.parseRole(rs),
                userId
        );
    }

    @Override
    public Map<Long, List<Role>> findByUserIds(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        String placeholders = String.join(",", userIds.stream().map(id -> "?").toList());
        Map<Long, List<Role>> grouped = new LinkedHashMap<>();
        for (Long id : userIds) {
            grouped.put(id, new ArrayList<>());
        }
        jdbc.query(
                """
                SELECT ur.user_id, r.id, r.name
                FROM user_role ur
                JOIN roles r ON r.id = ur.role_id
                WHERE ur.user_id IN (%s)
                ORDER BY ur.user_id, r.id
                """.formatted(placeholders),
                rs -> {
                    long userId = rs.getLong("user_id");
                    grouped.computeIfAbsent(userId, key -> new ArrayList<>())
                            .add(parser.parseRole(rs));
                },
                userIds.toArray()
        );
        return Collections.unmodifiableMap(grouped);
    }

    @Override
    public void assign(long userId, Role role) {
        try {
            jdbc.update(
                    "INSERT INTO user_role (user_id, role_id) VALUES (?, ?)",
                    userId,
                    role.id()
            );
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("role already assigned");
        }
    }

    @Override
    public void replace(long userId, List<Role> assigned) {
        jdbc.update("DELETE FROM user_role WHERE user_id = ?", userId);
        for (Role role : assigned) {
            jdbc.update("INSERT INTO user_role (user_id, role_id) VALUES (?, ?)", userId, role.id());
        }
    }

    @Override
    public long open(long userId, Instant expiresAt) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO sessions (user_id, expires_at) VALUES (?, ?)",
                    new String[]{"id"}
            );
            statement.setLong(1, userId);
            statement.setTimestamp(2, Timestamp.from(expiresAt));
            return statement;
        }, keys);
        Number key = keys.getKey();
        if (key == null) {
            throw new IllegalStateException("session id was not generated");
        }
        return key.longValue();
    }

    @Override
    public Optional<Session> findSession(long id) {
        return querySession(
                """
                SELECT id, user_id, created_at, expires_at, closed_at, active
                FROM sessions
                WHERE id = ?
                """,
                id
        );
    }

    @Override
    public Optional<Session> findLast(long userId) {
        return querySession(
                """
                SELECT id, user_id, created_at, expires_at, closed_at, active
                FROM sessions
                WHERE user_id = ?
                ORDER BY created_at DESC, id DESC
                LIMIT 1
                """,
                userId
        );
    }

    @Override
    public void close(long sessionId) {
        jdbc.update(
                """
                UPDATE sessions
                SET active = FALSE, closed_at = CURRENT_TIMESTAMP
                WHERE id = ? AND active = TRUE
                """,
                sessionId
        );
    }

    private Optional<User> queryUser(String sql, Object... args) {
        List<User> found = jdbc.query(sql, (rs, rowNum) -> parser.parseUser(rs), args);
        return found.stream().findFirst();
    }

    private Optional<Session> querySession(String sql, Object... args) {
        List<Session> found = jdbc.query(sql, (rs, rowNum) -> parser.parseSession(rs), args);
        return found.stream().findFirst();
    }
}
