package com.twitter.twitter.repository;

public final class SqlConstants {

    public static final String CREATE_MESSAGE = """
            INSERT INTO messages (text, author_id)
            VALUES (?, ?)
            RETURNING id, text, author_id, created_at, updated_at
            """;

    public static final String GET_MESSAGE_BY_ID = """
            SELECT id, text, author_id, created_at, updated_at
            FROM messages
            WHERE id = ?
            """;

    public static final String UPDATE_MESSAGE = """
            UPDATE messages
            SET text = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ? AND author_id = ?
            RETURNING id, text, author_id, created_at, updated_at
            """;

    public static final String DELETE_MESSAGE = """
            DELETE FROM messages WHERE id = ?
            """;

    public static final String GET_MESSAGES_BY_AUTHOR = """
            SELECT id, text, author_id, created_at, updated_at
            FROM messages
            WHERE author_id = ?
            ORDER BY created_at DESC, id DESC
            LIMIT ?
            """;

    public static final String GET_FEED = """
            SELECT m.id, m.text, m.author_id, m.created_at, m.updated_at
            FROM subscriptions s
            JOIN messages m ON m.author_id = s.author_id
            WHERE s.subscriber_id = ?
              AND (? IS NULL OR (m.created_at, m.id) < (
                    SELECT created_at, id FROM messages WHERE id = ?
                  ))
            ORDER BY m.created_at DESC, m.id DESC
            LIMIT ?
            """;

    public static final String CREATE_SUBSCRIPTION = """
            INSERT INTO subscriptions (subscriber_id, author_id)
            VALUES (?, ?)
            ON CONFLICT ON CONSTRAINT uq_subscription DO NOTHING
            RETURNING id, subscriber_id, author_id, created_at
            """;

    public static final String DELETE_SUBSCRIPTION = """
            DELETE FROM subscriptions
            WHERE subscriber_id = ? AND author_id = ?
            """;

    public static final String GET_MY_SUBSCRIPTIONS = """
            SELECT id, subscriber_id, author_id, created_at
            FROM subscriptions
            WHERE subscriber_id = ?
            ORDER BY created_at DESC
            """;

    public static final String GET_AUTHOR_SUBSCRIBERS = """
            SELECT id, subscriber_id, author_id, created_at
            FROM subscriptions
            WHERE author_id = ?
            ORDER BY created_at DESC
            LIMIT ?
            """;

    private SqlConstants() {
    }
}
