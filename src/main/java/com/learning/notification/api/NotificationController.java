package com.learning.notification.api;

import com.learning.notification.domain.Notification;
import com.learning.notification.domain.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<Notification> getNotifications(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "20") int limit,
            @AuthenticationPrincipal(expression = "name") String userId
    ) {
        if (limit <= 0 || limit > 50) {
            throw new IllegalArgumentException("limit must be between 1 and 50");
        }
        return notificationService.getNotifications(Long.valueOf(userId), unreadOnly, limit);
    }

    @GetMapping("/unread-count")
    public long getUnreadCount(Principal principal) {
        Long userId = Long.valueOf(principal.getName());
        return notificationService.getUnreadCount(userId);
    }

    @PostMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAsRead(
            @PathVariable UUID id,
            Principal principal
    ) {
        Long userId = Long.valueOf(principal.getName());
        notificationService.markAsRead(id, userId);
    }

}
