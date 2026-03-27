package com.shinhan.latte.global.redis;

import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class DistributedLockAspect {

    private final RedisDistributedLock redisDistributedLock;

    @Around("@annotation(distributedLock)")
    public Object around(ProceedingJoinPoint joinPoint, DistributedLock distributedLock) throws Throwable {

        String lockKey = "lock:" + distributedLock.key();
        String lockValue = UUID.randomUUID().toString();
        long waitTime = distributedLock.waitTime();
        long leaseTime = distributedLock.leaseTime();

        boolean lockAcquired = false;
        long startTime = System.currentTimeMillis();

        try {
            // 락 획득 시도
            while (!lockAcquired && (System.currentTimeMillis() - startTime) < waitTime * 1000) {
                lockAcquired = redisDistributedLock.acquireLock(lockKey, lockValue, leaseTime);

                if (!lockAcquired) {
                    throw new CustomException(ErrorCode.LOCK_ACQUISITION_FAILED);
                }
            }

            if (!lockAcquired) {
                log.warn("락 획득 실패 - 대기 시간 초과: key={}", lockKey);
                throw new CustomException(ErrorCode.LOCK_ACQUISITION_FAILED);
            }

            // 비즈니스 로직 실행
            return joinPoint.proceed();

        } finally {
            if (lockAcquired) {
                redisDistributedLock.releaseLock(lockKey, lockValue);
            }
        }
    }
}