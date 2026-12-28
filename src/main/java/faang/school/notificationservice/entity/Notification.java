package faang.school.notificationservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "notification")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private UUID receiverId;

    /** The person who did something. Empty for badges. */
    private UUID actorId;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    private Long postId;

    private Long commentId;

    private String badgeTitle;

    private Long albumId;

    /** As it was at that moment. */
    private String albumTitle;

    private Instant createdAt;

    /** Empty until the receiver has seen it. */
    private Instant readAt;
}
