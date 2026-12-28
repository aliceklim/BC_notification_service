package faang.school.notificationservice.service;

import faang.school.notificationservice.dto.NotificationEvent;
import faang.school.notificationservice.entity.NotificationType;
import faang.school.notificationservice.exception.InvalidEventException;
import faang.school.notificationservice.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {
    private static final UUID ALICE = new UUID(0L, 1L);
    private static final UUID BOB = new UUID(0L, 2L);
    private static final Instant NOW = Instant.parse("2026-12-27T10:00:00Z");

    @Mock
    private NotificationRepository repository;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        service = new NotificationService(repository, 90);
    }

    @Test
    void savesEvent() {
        service.save(new NotificationEvent(NotificationType.COMMENT_LIKED, ALICE, BOB, 7L, 3L, null, null, null, NOW));

        verify(repository).saveOnce(ALICE, BOB, "COMMENT_LIKED", 7L, 3L, null, null, null, NOW);
    }

    @Test
    void savesLikedAlbumWithItsTitle() {
        service.save(new NotificationEvent(NotificationType.ALBUM_LIKED, ALICE, BOB, null, null, null, 5L, "Kafka", NOW));

        verify(repository).saveOnce(ALICE, BOB, "ALBUM_LIKED", null, null, null, 5L, "Kafka", NOW);
    }

    @Test
    void savesBadgeWithoutActor() {
        service.save(new NotificationEvent(NotificationType.BADGE_EARNED, ALICE, null, null, null, "Storyteller", null, null, NOW));

        verify(repository).saveOnce(ALICE, null, "BADGE_EARNED", null, null, "Storyteller", null, null, NOW);
    }

    @Test
    void ignoresOwnActions() {
        service.save(new NotificationEvent(NotificationType.POST_LIKED, ALICE, ALICE, 7L, null, null, null, null, NOW));

        verifyNoInteractions(repository);
    }

    @Test
    void refusesIncompleteEvents() {
        assertRefused(new NotificationEvent(null, ALICE, BOB, null, null, null, null, null, NOW));
        assertRefused(new NotificationEvent(NotificationType.FOLLOWED, null, BOB, null, null, null, null, null, NOW));
        assertRefused(new NotificationEvent(NotificationType.FOLLOWED, ALICE, null, null, null, null, null, null, NOW));
        assertRefused(new NotificationEvent(NotificationType.POST_LIKED, ALICE, BOB, null, null, null, null, null, NOW));
        assertRefused(new NotificationEvent(NotificationType.POST_COMMENTED, ALICE, BOB, 7L, null, null, null, null, NOW));
        assertRefused(new NotificationEvent(NotificationType.FOLLOWED, ALICE, BOB, 7L, null, null, null, null, NOW));
        assertRefused(new NotificationEvent(NotificationType.FOLLOWED, ALICE, BOB, null, null, "Storyteller", null, null, NOW));
        assertRefused(new NotificationEvent(NotificationType.BADGE_EARNED, ALICE, null, null, null, null, null, null, NOW));
        assertRefused(new NotificationEvent(NotificationType.ALBUM_LIKED, ALICE, BOB, null, null, null, 5L, null, NOW));
        assertRefused(new NotificationEvent(NotificationType.ALBUM_LIKED, ALICE, BOB, null, null, null, null, "Kafka", NOW));
        assertRefused(new NotificationEvent(NotificationType.FOLLOWED, ALICE, BOB, null, null, null, 5L, "Kafka", NOW));
        assertRefused(new NotificationEvent(NotificationType.BADGE_EARNED, ALICE, BOB, null, null, "Storyteller", null, null, NOW));
    }

    @Test
    void deletesAfter90Days() {
        service.deleteOld();

        ArgumentCaptor<Instant> before = ArgumentCaptor.forClass(Instant.class);
        verify(repository).deleteOlderThan(before.capture());
        assertThat(before.getValue()).isCloseTo(Instant.now().minus(Duration.ofDays(90)),
                within(1, ChronoUnit.MINUTES));
    }

    private void assertRefused(NotificationEvent event) {
        assertThatThrownBy(() -> service.save(event)).isInstanceOf(InvalidEventException.class);
        verifyNoInteractions(repository);
    }
}
