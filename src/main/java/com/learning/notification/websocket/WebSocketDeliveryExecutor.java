package com.learning.notification.websocket;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.*;

@Slf4j
@Component
public class WebSocketDeliveryExecutor {

    private final ExecutorService executor =
            new ThreadPoolExecutor(
                    8,                     // core threads
                    16,                    // max threads
                    60, TimeUnit.SECONDS,
                    new ArrayBlockingQueue<>(1000), // bounded queue
                    new ThreadPoolExecutor.AbortPolicy() // reject on overload
            );

    public void submit(Runnable task) {
        try {
            executor.submit(task);
        } catch (RejectedExecutionException e) {
            log.warn("WebSocket delivery queue full, dropping message");
        }
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
    }
}
