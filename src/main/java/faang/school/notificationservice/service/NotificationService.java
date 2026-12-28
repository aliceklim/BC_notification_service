package faang.school.notificationservice.service;

import faang.school.notificationservice.dto.NotificationDto;
import faang.school.notificationservice.dto.NotificationEvent;
import faang.school.notificationservice.entity.Notification;
import faang.school.notificationservice.entity.NotificationType;
import faang.school.notificationservice.exception.InvalidEventException;
import faang.school.notificationservice.repository.NotificationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
public class NotificationService {
    private static final int PAGE_SIZE = 20;

    private final NotificationRepository repository;
    private final Duration keep;

    public NotificationService(NotificationRepository repository, @Value("${notifications.keep-days}") int keepDays) {
        this.repository = repository;
        this.keep = Duration.ofDays(keepDays);
    }

    @Transactional
    public void save(NotificationEvent event) {
        validate(event);
        // Nobody needs to hear about their own actions
        if (event.receiverId().equals(event.actorId())) {
            return;
        }
        Instant createdAt = event.createdAt() == null ? Instant.now() : event.createdAt();
        repository.saveOnce(event.receiverId(), event.actorId(), event.type().name(),
                event.postId(), event.commentId(), event.badgeTitle(), event.albumId(), event.albumTitle(),
                createdAt);
    }

    /** Newest first. */
    @Transactional(readOnly = true)
    public Page<NotificationDto> getOwn(UUID userId, int page) {
        return repository.findAllByReceiverIdOrderByIdDesc(userId, PageRequest.of(page, PAGE_SIZE))
                .map(NotificationService::toDto);
    }

    @Transactional(readOnly = true)
    public long countUnread(UUID userId) {
        return repository.countByReceiverIdAndReadAtIsNull(userId);
    }

    /** Only up to the last one the user saw, because a new one can arrive while they are reading. */
    @Transactional
    public void markRead(UUID userId, long lastSeenId) {
        repository.markRead(userId, lastSeenId, Instant.now());
    }

    @Transactional
    @Scheduled(cron = "0 0 4 * * *")
    public void deleteOld() {
        int deleted = repository.deleteOlderThan(Instant.now().minus(keep));
        log.info("Deleted {} old notifications", deleted);
    }

    private static void validate(NotificationEvent event) {
        NotificationType type = event.type();
        if (type == null || event.receiverId() == null
                || type.isCausedBySomeone() != (event.actorId() != null)
                || type.isAboutPost() != (event.postId() != null)
                || type.isAboutComment() != (event.commentId() != null)
                || type.isAboutBadge() != (event.badgeTitle() != null)
                || type.isAboutAlbum() != (event.albumId() != null)
                || type.isAboutAlbum() != (event.albumTitle() != null)) {
            throw new InvalidEventException("Incomplete event: " + event);
        }
    }

    private static NotificationDto toDto(Notification notification) {
        return new NotificationDto(notification.getId(), notification.getType(), notification.getActorId(),
                notification.getPostId(), notification.getCommentId(), notification.getBadgeTitle(),
                notification.getAlbumId(), notification.getAlbumTitle(),
                notification.getCreatedAt(), notification.getReadAt() != null);
    }
}
