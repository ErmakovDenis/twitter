package com.twitter.twitter.repository;

import com.twitter.twitter.domain.Message;
import com.twitter.twitter.domain.Subscription;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class DaoHelper {

    public Message mapMessage(ResultSet rs, int rowNum) throws SQLException {
        return new Message(
                rs.getLong("id"),
                rs.getString("text"),
                rs.getLong("author_id"),
                instant(rs.getTimestamp("created_at")),
                instant(rs.getTimestamp("updated_at"))
        );
    }

    public Subscription mapSubscription(ResultSet rs, int rowNum) throws SQLException {
        return new Subscription(
                rs.getLong("id"),
                rs.getLong("subscriber_id"),
                rs.getLong("author_id"),
                instant(rs.getTimestamp("created_at"))
        );
    }

    private static Instant instant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
