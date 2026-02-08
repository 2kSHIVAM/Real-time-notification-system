package com.learning.notification.demo;

import com.learning.notification.domain.NotificationService;
import com.learning.notification.domain.NotificationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
@RequiredArgsConstructor
public class DemoNotificationJob {

    private final NotificationService notificationService;
    private final TaskScheduler taskScheduler;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // track running jobs per user
    private final Map<Long, ScheduledFuture<?>> runningJobs = new ConcurrentHashMap<>();

    public synchronized void startForUser(Long userId) {

        // prevent duplicate demo jobs for same user
        if (runningJobs.containsKey(userId)) {
            log.info("Demo job already running for user {}", userId);
            return;
        }

        AtomicInteger counter = new AtomicInteger(0);

        ScheduledFuture<?> future = taskScheduler.scheduleAtFixedRate(() -> {
            int count = counter.incrementAndGet();

            if (count > 6) { // 6 × 10s = 60s
                stopForUser(userId);
                return;
            }

            ObjectNode payload = objectMapper.createObjectNode();
            payload.put("message", "Demo notification #" + count);

            notificationService.createNotification(
                    userId,
                    NotificationType.SYSTEM,
                    payload
            );

            log.info("Demo notification {} sent to user {}", count, userId);

        }, Duration.ofSeconds(10));

        runningJobs.put(userId, future);
    }

    private synchronized void stopForUser(Long userId) {
        ScheduledFuture<?> future = runningJobs.remove(userId);
        if (future != null) {
            future.cancel(false);
            log.info("Demo job stopped for user {}", userId);
        }
    }

    public synchronized boolean isRunning(Long userId) {
        ScheduledFuture<?> future = runningJobs.get(userId);
        return future != null && !future.isCancelled();
    }

    public synchronized void stopForUserExternally(Long userId) {
        ScheduledFuture<?> future = runningJobs.remove(userId);
        if (future != null) {
            future.cancel(false);
            log.info("Demo job manually stopped for user {}", userId);
        }
    }

}
