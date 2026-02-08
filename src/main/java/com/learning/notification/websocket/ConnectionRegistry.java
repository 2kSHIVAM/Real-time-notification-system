package com.learning.notification.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class ConnectionRegistry {

    private final Map<String, WebSocketSession> connections = new ConcurrentHashMap<>();

    public void add(String connectionId, WebSocketSession session) {
        connections.put(connectionId, session);
        log.info("Connection added: {}", connectionId);
    }

    public void remove(String connectionId) {
        connections.remove(connectionId);
        log.info("Connection removed: {}", connectionId);
    }

    public WebSocketSession get(String connectionId) {
        return connections.get(connectionId);
    }
}
