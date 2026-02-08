package com.learning.notification.domain;

import com.learning.notification.persistence.JsonNodeConverter;
import jakarta.persistence.*;
import lombok.*;
import tools.jackson.databind.JsonNode;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "notifications",
        indexes = {
                @Index(name = "idx_notifications_user_created", columnList = "userId, createdAt DESC"),
                @Index(name = "idx_notifications_user_unread", columnList = "userId", unique = false)
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    private UUID id;

    @Column(nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Convert(converter = JsonNodeConverter.class)
    private JsonNode payload;

    @Column(nullable = false)
    private boolean isRead = false;

    private OffsetDateTime readAt;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = OffsetDateTime.now();
    }
}
