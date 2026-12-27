-- Nobody else causes a badge, so these notifications have no actor
ALTER TABLE notification ALTER COLUMN actor_id DROP NOT NULL;
ALTER TABLE notification ADD COLUMN badge_title VARCHAR(64);

DROP INDEX notification_once_idx;
CREATE UNIQUE INDEX notification_once_idx
    ON notification (receiver_id, COALESCE(actor_id, '00000000-0000-0000-0000-000000000000'), type,
                     COALESCE(post_id, 0), COALESCE(comment_id, 0), COALESCE(badge_title, ''));
