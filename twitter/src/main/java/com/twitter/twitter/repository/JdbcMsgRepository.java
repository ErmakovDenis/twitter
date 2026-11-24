package com.twitter.twitter.repository;

import com.twitter.twitter.domain.Message;
import com.twitter.twitter.domain.MsgRepository;
import com.twitter.twitter.domain.Subscription;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcMsgRepository implements MsgRepository {

    private final JdbcTemplate jdbc;
    private final DaoHelper dao;

    public JdbcMsgRepository(JdbcTemplate jdbc, DaoHelper dao) {
        this.jdbc = jdbc;
        this.dao = dao;
    }

    @Override
    public Message createMessage(long authorId, String text) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO messages (text, author_id) VALUES (?, ?)",
                    new String[]{"id"}
            );
            statement.setString(1, text);
            statement.setLong(2, authorId);
            return statement;
        }, keys);
        Number key = keys.getKey();
        if (key == null) {
            throw new IllegalStateException("message id was not generated");
        }
        return findById(key.longValue()).orElseThrow();
    }

    @Override
    public Optional<Message> findById(long id) {
        List<Message> found = jdbc.query(SqlConstants.GET_MESSAGE_BY_ID, dao::mapMessage, id);
        return found.stream().findFirst();
    }

    @Override
    public Optional<Message> updateMessage(long id, long authorId, String text) {
        int updated = jdbc.update(
                """
                UPDATE messages
                SET text = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ? AND author_id = ?
                """,
                text,
                id,
                authorId
        );
        if (updated == 0) {
            return Optional.empty();
        }
        return findById(id);
    }

    @Override
    public int deleteMessage(long id) {
        return jdbc.update(SqlConstants.DELETE_MESSAGE, id);
    }

    @Override
    public List<Message> findByAuthor(long authorId, int limit) {
        return jdbc.query(SqlConstants.GET_MESSAGES_BY_AUTHOR, dao::mapMessage, authorId, limit);
    }

    @Override
    public List<Message> findFeed(long subscriberId, int limit, Long afterId) {
        if (afterId == null) {
            return jdbc.query(
                    """
                    SELECT m.id, m.text, m.author_id, m.created_at, m.updated_at
                    FROM subscriptions s
                    JOIN messages m ON m.author_id = s.author_id
                    WHERE s.subscriber_id = ?
                    ORDER BY m.created_at DESC, m.id DESC
                    LIMIT ?
                    """,
                    dao::mapMessage,
                    subscriberId,
                    limit
            );
        }
        return jdbc.query(
                """
                SELECT m.id, m.text, m.author_id, m.created_at, m.updated_at
                FROM subscriptions s
                JOIN messages m ON m.author_id = s.author_id
                WHERE s.subscriber_id = ?
                  AND (m.created_at, m.id) < (SELECT created_at, id FROM messages WHERE id = ?)
                ORDER BY m.created_at DESC, m.id DESC
                LIMIT ?
                """,
                dao::mapMessage,
                subscriberId,
                afterId,
                limit
        );
    }

    @Override
    public Optional<Subscription> createSubscription(long subscriberId, long authorId) {
        KeyHolder keys = new GeneratedKeyHolder();
        try {
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO subscriptions (subscriber_id, author_id) VALUES (?, ?)",
                        new String[]{"id"}
                );
                statement.setLong(1, subscriberId);
                statement.setLong(2, authorId);
                return statement;
            }, keys);
        } catch (DataIntegrityViolationException exception) {
            return Optional.empty();
        }
        Number key = keys.getKey();
        if (key == null) {
            return Optional.empty();
        }
        List<Subscription> found = jdbc.query(
                """
                SELECT id, subscriber_id, author_id, created_at
                FROM subscriptions
                WHERE id = ?
                """,
                dao::mapSubscription,
                key.longValue()
        );
        return found.stream().findFirst();
    }

    @Override
    public int deleteSubscription(long subscriberId, long authorId) {
        return jdbc.update(SqlConstants.DELETE_SUBSCRIPTION, subscriberId, authorId);
    }

    @Override
    public List<Subscription> findAuthorsBySubscriber(long subscriberId) {
        return jdbc.query(SqlConstants.GET_MY_SUBSCRIPTIONS, dao::mapSubscription, subscriberId);
    }

    @Override
    public List<Subscription> findSubscribers(long authorId, int limit) {
        return jdbc.query(SqlConstants.GET_AUTHOR_SUBSCRIBERS, dao::mapSubscription, authorId, limit);
    }
}
