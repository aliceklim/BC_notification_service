package faang.school.notificationservice.controller;

import faang.school.notificationservice.dto.NotificationDto;
import faang.school.notificationservice.dto.UnreadCountDto;
import faang.school.notificationservice.service.NotificationService;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Always about the logged-in user, so there is no way to ask for someone else's notifications. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public Page<NotificationDto> getNotifications(@Parameter(hidden = true) @AuthenticationPrincipal Jwt login,
                                                  @RequestParam(defaultValue = "0") int page) {
        return notificationService.getOwn(userId(login), page);
    }

    @GetMapping("/unread-count")
    public UnreadCountDto countUnread(@Parameter(hidden = true) @AuthenticationPrincipal Jwt login) {
        return new UnreadCountDto(notificationService.countUnread(userId(login)));
    }

    @PutMapping("/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@Parameter(hidden = true) @AuthenticationPrincipal Jwt login,
                         @RequestParam long lastSeenId) {
        notificationService.markRead(userId(login), lastSeenId);
    }

    private static UUID userId(Jwt login) {
        return UUID.fromString(login.getSubject());
    }
}
