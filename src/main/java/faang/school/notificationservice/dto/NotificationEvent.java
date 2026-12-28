package faang.school.notificationservice.dto;

import faang.school.notificationservice.entity.NotificationType;

import java.time.Instant;
import java.util.UUID;

/** What other services send through Kafka when a person should hear about something. */
public record NotificationEvent(NotificationType type,
                                UUID receiverId,
                                UUID actorId,
                                Long postId,
                                Long commentId,
                                String badgeTitle,
                                Long albumId,
                                String albumTitle,
                                Instant createdAt) {
}
