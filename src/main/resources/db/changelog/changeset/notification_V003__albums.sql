ALTER TABLE notification ADD COLUMN album_id BIGINT;
ALTER TABLE notification ADD COLUMN album_title VARCHAR(64);

-- Without the title, so that a renamed album does not give a second notification
DROP INDEX notification_once_idx;
CREATE UNIQUE INDEX notification_once_idx
    ON notification (receiver_id, COALESCE(actor_id, '00000000-0000-0000-0000-000000000000'), type,
                     COALESCE(post_id, 0), COALESCE(comment_id, 0), COALESCE(badge_title, ''),
                     COALESCE(album_id, 0));
