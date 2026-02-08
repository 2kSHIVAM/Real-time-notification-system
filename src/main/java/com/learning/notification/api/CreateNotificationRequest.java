package com.learning.notification.api;

import com.learning.notification.domain.NotificationType;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
public class CreateNotificationRequest {
    private Long userId;
    private NotificationType type;
    private JsonNode payload;
}
