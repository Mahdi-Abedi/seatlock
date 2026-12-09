package com.seatlock.booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SeatLockService {

    private static final Duration TTL = Duration.ofMinutes(10);
    private static final DefaultRedisScript<Long> RELEASE_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class
    );

    private final StringRedisTemplate redis;

    /**
     * @return a unique token if the lock was acquired, null otherwise.
     */
    public String tryAcquire(Long eventId, Long seatId) {
        String token = UUID.randomUUID().toString();
        Boolean ok = redis.opsForValue().setIfAbsent(key(eventId, seatId), token, TTL);
        return Boolean.TRUE.equals(ok) ? token : null;
    }

    /**
     * Release only if the token matches (avoids releasing someone else's lock).
     */
    public void release(Long eventId, Long seatId, String token) {
        redis.execute(RELEASE_SCRIPT, List.of(key(eventId, seatId)), token);
    }

    private String key(Long eventId, Long seatId) {
        return "seat:" + eventId + ":" + seatId;
    }
}
