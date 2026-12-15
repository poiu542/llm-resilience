package com.kyi.llmresilience.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisServiceTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ZSetOperations<String, String> zSetOperations;

    @InjectMocks
    private RedisService redisService;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
    }

    @Test
    @DisplayName("요청 수가 임계값 이하면 급증 감지 안 됨")
    void checkAndCount_belowThreshold_returnsFalse() {
        // given
        when(zSetOperations.count(anyString(), anyDouble(), anyDouble()))
                .thenReturn(10L); // 40건 이하

        // when
        boolean result = redisService.checkAndCount("user1");

        // then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("요청 수가 임계값 초과하면 급증 감지됨")
    void checkAndCount_aboveThreshold_returnsTrue() {
        // given
        when(zSetOperations.count(anyString(), anyDouble(), anyDouble()))
                .thenReturn(41L); // 40건 초과

        // when
        boolean result = redisService.checkAndCount("user1");

        // then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("요청마다 Redis에 기록됨")
    void checkAndCount_addsToRedis() {
        // given
        when(zSetOperations.count(anyString(), anyDouble(), anyDouble()))
                .thenReturn(1L);

        // when
        redisService.checkAndCount("user1");

        // then
        verify(zSetOperations, times(1)).add(anyString(), anyString(), anyDouble());
        verify(zSetOperations, times(1)).removeRangeByScore(anyString(), anyDouble(), anyDouble());
    }
}