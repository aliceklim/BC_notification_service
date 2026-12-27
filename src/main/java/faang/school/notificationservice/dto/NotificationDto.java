package faang.school.notificationservice.dto;

import faang.school.notificationservice.entity.NotificationType;

import java.time.Instant;
import java.util.UUID;

public record NotificationDto(long id,
                              NotificationType type,
                              UUID actorId,
                              Long postId,
                              Long commentId,
                              Instant createdAt,
                              boolean read) {
}
