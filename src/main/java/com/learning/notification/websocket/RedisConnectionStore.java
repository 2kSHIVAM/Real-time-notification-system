package com.learning.notification.websocket;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Set;

@Component
public class RedisConnectionStore {

    private final StringRedisTemplate redisTemplate;

    public RedisConnectionStore(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String key(Long userId) {
        return "user:" + userId + ":connections";
    }

    public void add(Long userId, String connectionId) {
        redisTemplate.opsForSet().add(key(userId), connectionId); // here using this method we can store many connection_id with single user_id
        redisTemplate.expire(key(userId), Duration.ofHours(1));
    }

    public void remove(Long userId, String connectionId) {
        redisTemplate.opsForSet().remove(key(userId), connectionId);
    }

    public Set<String> getConnections(Long userId) {
        return redisTemplate.opsForSet().members(key(userId));
    }
}
