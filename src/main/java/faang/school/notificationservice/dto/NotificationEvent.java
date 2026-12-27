package faang.school.notificationservice.dto;

import faang.school.notificationservice.entity.NotificationType;

import java.time.Instant;
import java.util.UUID;

/** What other services send through Kafka when someone does something that another person should hear about. */
public record NotificationEvent(NotificationType type,
                                UUID receiverId,
                                UUID actorId,
                                Long postId,
                                Long commentId,
                                Instant createdAt) {
}
