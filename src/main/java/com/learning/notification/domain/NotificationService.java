package com.learning.notification.domain;

import com.learning.notification.kafka.NotificationProducer;
import com.learning.notification.persistence.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;
    private final NotificationProducer producer;
    private static final ObjectMapper objectMapper = new ObjectMapper();


    public List<Notification> getNotifications(
            Long userId,
            boolean unreadOnly,
            int limit
    ) {
        PageRequest page = PageRequest.of(0, limit);

        if (unreadOnly) {
            return repository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId, page);
        }

        return repository.findByUserIdOrderByCreatedAtDesc(userId, page);
    }

    public long getUnreadCount(Long userId) {
        return repository.countByUserIdAndIsReadFalse(userId);
    }

    public void markAsRead(UUID notificationId, Long userId) {
        Notification notification = repository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));

        if (!notification.getUserId().equals(userId)) {
            throw new SecurityException("Forbidden");
        }

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(java.time.OffsetDateTime.now());
            repository.save(notification);
        }
    }

    public Notification createNotification(
            Long userId,
            NotificationType type,
            JsonNode payload
    ) {

        Notification notification = Notification.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .type(type)
                .payload(payload)
                .isRead(false)
                .createdAt(OffsetDateTime.now())
                .build();

        Notification saved = repository.save(notification);
        producer.publish(saved);

        return saved;
    }

}
