package faang.school.notificationservice.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import faang.school.notificationservice.dto.NotificationEvent;
import faang.school.notificationservice.entity.NotificationType;
import faang.school.notificationservice.exception.InvalidEventException;
import faang.school.notificationservice.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class NotificationEventListenerTest {
    private final ObjectMapper objectMapper = Jackson2ObjectMapperBuilder.json().build();
    private final NotificationService service = mock(NotificationService.class);
    private final NotificationEventListener listener = new NotificationEventListener(objectMapper, service);

    @Test
    void readsMessage() {
        listener.receive("""
                {"type":"POST_LIKED","receiverId":"00000000-0000-0000-0000-000000000001",
                 "actorId":"00000000-0000-0000-0000-000000000002","postId":7,
                 "createdAt":"2026-12-27T10:00:00Z","somethingNew":true}""");

        verify(service).save(new NotificationEvent(NotificationType.POST_LIKED, new UUID(0L, 1L), new UUID(0L, 2L),
                7L, null, null, null, null, Instant.parse("2026-12-27T10:00:00Z")));
    }

    @Test
    void refusesUnreadableMessages() {
        for (String message : new String[]{"", "hello", "null", "{\"type\":\"UNKNOWN\"}", "{\"actorId\":\"bob\"}"}) {
            assertThatThrownBy(() -> listener.receive(message)).isInstanceOf(InvalidEventException.class);
        }
        verifyNoInteractions(service);
    }
}
