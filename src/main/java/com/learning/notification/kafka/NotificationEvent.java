package com.learning.notification.kafka;

import com.learning.notification.domain.NotificationType;
import lombok.*;
import tools.jackson.databind.JsonNode;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {

    private UUID notificationId;
    private Long userId;
    private NotificationType type;
    private JsonNode payload;
    private OffsetDateTime createdAt;
}
