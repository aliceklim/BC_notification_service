package faang.school.notificationservice.repository;

import faang.school.notificationservice.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findAllByReceiverIdOrderByIdDesc(UUID receiverId, Pageable pageable);

    long countByReceiverIdAndReadAtIsNull(UUID receiverId);

    /** Does nothing when the receiver already has this notification. */
    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO notification (receiver_id, actor_id, type, post_id, comment_id, created_at)
            VALUES (:receiverId, :actorId, :type, CAST(:postId AS BIGINT), CAST(:commentId AS BIGINT), :createdAt)
            ON CONFLICT DO NOTHING
            """)
    int saveOnce(UUID receiverId, UUID actorId, String type, Long postId, Long commentId, Instant createdAt);

    @Modifying
    @Query("""
            UPDATE Notification n SET n.readAt = :now
            WHERE n.receiverId = :receiverId AND n.id <= :lastSeenId AND n.readAt IS NULL
            """)
    int markRead(UUID receiverId, long lastSeenId, Instant now);

    @Modifying
    @Query("DELETE FROM Notification n WHERE n.createdAt < :before")
    int deleteOlderThan(Instant before);
}
