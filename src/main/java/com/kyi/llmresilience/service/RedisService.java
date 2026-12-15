package com.kyi.llmresilience.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedisTemplate<String, String> redisTemplate;

    private static final String KEY_PREFIX = "llm:request:";
    private static final int WINDOW_SIZE = 60;      // 60초 윈도우
    private static final int THRESHOLD = 10000;         // 분당 40건 임계값

    public boolean checkAndCount(String userId) {
        String key = KEY_PREFIX + "global";
        long now = Instant.now().toEpochMilli();
        long windowStart = now - (WINDOW_SIZE * 1000);

        // 오래된 데이터 제거
        redisTemplate.opsForZSet().removeRangeByScore(key, 0, windowStart);

        // 현재 요청 추가
        redisTemplate.opsForZSet().add(key, String.valueOf(now), now);

        // TTL 설정 (윈도우 크기만큼)
        redisTemplate.expire(key, WINDOW_SIZE, TimeUnit.SECONDS);

        // 현재 윈도우 요청 수 확인
        Long count = redisTemplate.opsForZSet().count(key, windowStart, now);

        System.out.println("현재 분당 요청 수: " + count);

        // 임계값 초과 시 급증 감지
        if (count != null && count > THRESHOLD) {
            System.out.println("급증 감지! 분당 요청 수: " + count);
            return true;
        }
        return false;
    }
}