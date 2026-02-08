package com.learning.notification.kafka;

import com.learning.notification.domain.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class NotificationProducer {

    private static final String TOPIC = "notification-events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void publish(Notification notification) {
        try {
            NotificationEvent event = NotificationEvent.builder()
                    .notificationId(notification.getId())
                    .userId(notification.getUserId())
                    .type(notification.getType())
                    .payload(notification.getPayload())
                    .createdAt(notification.getCreatedAt())
                    .build();

            String message = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    TOPIC,
                    notification.getUserId().toString(),
                    message
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish notification event", e);
        }
    }
}
