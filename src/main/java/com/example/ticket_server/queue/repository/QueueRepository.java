package com.example.ticket_server.queue.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class QueueRepository {

    private final StringRedisTemplate redisTemplate;

    // 대기열 키 이름 (상수로 관리)
    private static final String WAITING_KEY = "queue:waiting";

    // 1. 대기열 등록 (줄 서기) - ZADD
    // Redis 명령어: ZADD queue:waiting <현재시간> <UserId>
    public Boolean register(Long userId) {
        long score = System.currentTimeMillis(); // 점수 = 현재 시간 (먼저 들어 온 사람이 1등)
        return redisTemplate.opsForZSet().add(WAITING_KEY, userId.toString(), score);
    }

    // 2. 대기 순번 확인 ( 내 앞에 몇 명? ) - ZRANK
    // Redis 명령어 : ZRANK queue:waiting <UserId>
    // 반환값 : 0이면 1등 (맨 앞), null 이면 대기열 x
    public Long getRank(Long userId) {
        return redisTemplate.opsForZSet().rank(WAITING_KEY, userId.toString());
    }
}
