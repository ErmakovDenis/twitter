CREATE TABLE messages (
    id         BIGSERIAL PRIMARY KEY,
    text       TEXT NOT NULL CHECK (char_length(text) BETWEEN 1 AND 2000),
    author_id  BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_messages_feed ON messages (author_id, created_at DESC, id DESC);

CREATE TABLE subscriptions (
    id            BIGSERIAL PRIMARY KEY,
    subscriber_id BIGINT NOT NULL,
    author_id     BIGINT NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_subscription UNIQUE (subscriber_id, author_id),
    CONSTRAINT chk_not_self CHECK (subscriber_id <> author_id)
);

CREATE INDEX idx_subscriptions_author ON subscriptions (author_id);
