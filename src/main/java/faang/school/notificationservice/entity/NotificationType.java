package faang.school.notificationservice.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NotificationType {
    POST_LIKED(true, false),
    COMMENT_LIKED(true, true),
    POST_COMMENTED(true, true),
    FOLLOWED(false, false),
    RECOMMENDED(false, false);

    private final boolean aboutPost;
    private final boolean aboutComment;
}
