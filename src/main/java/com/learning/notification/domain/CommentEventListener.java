package com.learning.notification.domain;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommentEventListener {

    private final NotificationService notificationService;

    public void onCommentCreated(
            Long postOwnerId,
            Long commenterId,
            Long postId
    ) {
        notificationService.createNotification(
                postOwnerId,
                NotificationType.COMMENT,
                NotificationPayloads.commentPayload(postId, commenterId)
        );
    }
}
