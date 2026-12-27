CREATE TABLE notification (
    id BIGSERIAL PRIMARY KEY,
    receiver_id UUID NOT NULL,
    actor_id UUID NOT NULL,
    type VARCHAR(32) NOT NULL,
    post_id BIGINT,
    comment_id BIGINT,
    created_at TIMESTAMPTZ NOT NULL,
    read_at TIMESTAMPTZ,

    CONSTRAINT notification_not_for_yourself CHECK (receiver_id <> actor_id)
);

-- Liking, unliking and liking again gives one notification. Kafka may also deliver the same message twice.
CREATE UNIQUE INDEX notification_once_idx
    ON notification (receiver_id, actor_id, type, COALESCE(post_id, 0), COALESCE(comment_id, 0));
CREATE INDEX notification_receiver_idx ON notification (receiver_id, id DESC);
CREATE INDEX notification_unread_idx ON notification (receiver_id) WHERE read_at IS NULL;
CREATE INDEX notification_created_idx ON notification (created_at);
