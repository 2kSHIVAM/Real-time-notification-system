package com.learning.notification.kafka;

import com.learning.notification.websocket.ConnectionRegistry;
import com.learning.notification.websocket.RedisConnectionStore;
import com.learning.notification.websocket.SessionSendLimiter;
import com.learning.notification.websocket.WebSocketDeliveryExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Set;

@Slf4j
@Component
public class NotificationConsumer {

    @Autowired
    private RedisConnectionStore redisStore;

    @Autowired
    private ConnectionRegistry registry;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WebSocketDeliveryExecutor executor;

    @Autowired
    private SessionSendLimiter limiter;


    @KafkaListener(
            topics = "notification-events",
            groupId = "notification-delivery-group"
    )
    public void consume(
            String message,
            Acknowledgment ack
    ) throws IOException {
        try {
            NotificationEvent event =
                    objectMapper.readValue(message, NotificationEvent.class);

            Set<String> connections =
                    redisStore.getConnections(event.getUserId());

            if (connections != null) {
                for (String connectionId : connections) {

                    if (!limiter.tryAcquire(connectionId)) {
                        // client too slow → drop
                        continue;
                    }

                    executor.submit(() -> {
                        try {
                            WebSocketSession session = registry.get(connectionId);
                            if (session != null && session.isOpen()) {
                                session.sendMessage(new TextMessage(message));
                            }
                        } catch (Exception e) {
                            // close on failure
                            try {
                                WebSocketSession session = registry.get(connectionId);
                                if (session != null) session.close();
                            } catch (Exception ignore) {}
                        } finally {
                            limiter.release(connectionId);
                        }
                    });
                }
            }

            ack.acknowledge();
        } catch (Exception e) {
            throw e; // Kafka retry
        }
    }
}
