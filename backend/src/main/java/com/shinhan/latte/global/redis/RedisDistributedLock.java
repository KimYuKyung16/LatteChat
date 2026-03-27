package com.shinhan.latte.global.redis;

import java.time.Duration;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class RedisDistributedLock {

    private final RedisTemplate<String, String> redisTemplate;

    // 락 획득
    public boolean acquireLock(String key, String value, long expireTime) {
        try {
            Boolean result = redisTemplate.opsForValue()
                .setIfAbsent(key, value, Duration.ofSeconds(expireTime));

            boolean acquired = result != null && result;
            if (acquired) {
                log.info("락 획득 성공: key={}, value={}", key, value);
            } else {
                log.warn("락 획득 실패: key={}", key);
            }
            return acquired;

        } catch (Exception e) {
            log.error("락 획득 중 오류 발생: key={}", key, e);
            return false;
        }
    }

    // 락 해제
    public boolean releaseLock(String key, String value) {
        try {
            // Lua 스크립트로 원자적 해제
            String luaScript =
                "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                    "    return redis.call('del', KEYS[1]) " +
                    "else " +
                    "    return 0 " +
                    "end";

            DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
            redisScript.setScriptText(luaScript);
            redisScript.setResultType(Long.class);

            Long result = redisTemplate.execute(redisScript,
                Collections.singletonList(key), value);

            boolean released = result != null && result > 0;
            if (released) {
                log.info("락 해제 성공: key={}, value={}", key, value);
            } else {
                log.warn("락 해제 실패 (이미 만료되었거나 다른 프로세스가 소유): key={}", key);
            }
            return released;

        } catch (Exception e) {
            log.error("락 해제 중 오류 발생: key={}", key, e);
            return false;
        }
    }

}