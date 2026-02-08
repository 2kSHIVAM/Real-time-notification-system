package com.learning.notification.websocket;

import io.lettuce.core.api.async.RedisFunctionAsyncCommands;
import jakarta.websocket.Session;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.rmi.server.RemoteRef;
import java.util.UUID;

@Slf4j
@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private final ConnectionRegistry registry;
    private final RedisConnectionStore redisStore;
    private final SessionSendLimiter limiter;

    public NotificationWebSocketHandler(ConnectionRegistry registry, RedisConnectionStore redisStore, SessionSendLimiter limiter) {
        this.registry = registry;
        this.redisStore = redisStore;
        this.limiter = limiter;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {

        Long userId = (Long) session.getAttributes().get("userId");
        String connectionId = UUID.randomUUID().toString();

        session.getAttributes().put("connectionId", connectionId);

        registry.add(connectionId, session);
        redisStore.add(userId, connectionId);

        log.info("WebSocket connected: {}", connectionId);
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status
    ) {

        Long userId = (Long) session.getAttributes().get("userId");
        String connectionId = (String) session.getAttributes().get("connectionId");
        if (connectionId != null) {
            registry.remove(connectionId);
            redisStore.remove(userId, connectionId);
            limiter.remove(connectionId);

        }
        log.info("WebSocket disconnected: {}", connectionId);
    }
}
