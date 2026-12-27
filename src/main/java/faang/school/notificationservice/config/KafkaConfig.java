package faang.school.notificationservice.config;

import faang.school.notificationservice.exception.InvalidEventException;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Slf4j
@Configuration
public class KafkaConfig {
    private static final long RETRY_AFTER_MS = 5_000;

    @Bean
    NewTopic notificationsTopic(@Value("${notifications.topic}") String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1).build();
    }

    /**
     * Waits until the database is back, so that no notification gets lost.
     * Messages that can never be saved are skipped, because they would block all the others.
     */
    @Bean
    DefaultErrorHandler kafkaErrorHandler() {
        var handler = new DefaultErrorHandler(
                (message, error) -> log.error("Skipped message {} of partition {}",
                        message.offset(), message.partition(), error),
                new FixedBackOff(RETRY_AFTER_MS, FixedBackOff.UNLIMITED_ATTEMPTS));
        handler.addNotRetryableExceptions(InvalidEventException.class, DataIntegrityViolationException.class);
        return handler;
    }
}
