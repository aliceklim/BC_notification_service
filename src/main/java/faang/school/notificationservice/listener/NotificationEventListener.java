package faang.school.notificationservice.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import faang.school.notificationservice.dto.NotificationEvent;
import faang.school.notificationservice.exception.InvalidEventException;
import faang.school.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationEventListener {
    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    @KafkaListener(topics = "${notifications.topic}")
    public void receive(String message) {
        notificationService.save(read(message));
    }

    private NotificationEvent read(String message) {
        NotificationEvent event;
        try {
            event = objectMapper.readValue(message, NotificationEvent.class);
        } catch (JsonProcessingException e) {
            throw new InvalidEventException("Unreadable event", e);
        }
        if (event == null) {
            throw new InvalidEventException("Empty event");
        }
        return event;
    }
}
