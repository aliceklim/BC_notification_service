package faang.school.notificationservice.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NotificationType {
    POST_LIKED(true, true, false, false, false),
    COMMENT_LIKED(true, true, true, false, false),
    ALBUM_LIKED(true, false, false, false, true),
    POST_COMMENTED(true, true, true, false, false),
    FOLLOWED(true, false, false, false, false),
    RECOMMENDED(true, false, false, false, false),
    RECOMMENDATION_REQUESTED(true, false, false, false, false),
    RECOMMENDATION_DECLINED(true, false, false, false, false),
    MENTORSHIP_REQUESTED(true, false, false, false, false),
    MENTORSHIP_ACCEPTED(true, false, false, false, false),
    MENTORSHIP_DECLINED(true, false, false, false, false),
    BADGE_EARNED(false, false, false, true, false);

    private final boolean causedBySomeone;
    private final boolean aboutPost;
    private final boolean aboutComment;
    private final boolean aboutBadge;
    private final boolean aboutAlbum;
}
