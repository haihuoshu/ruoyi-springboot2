package com.github.haihuoshu.framework.redis;

import com.ruoyi.common.enums.LimitType;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.ip.IpUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.Duration;

/**
 * 限流切面
 *
 * @author haihuoshu
 */
@Slf4j
@Aspect
@Component
public class RateLimiterAspect {

    private final RedissonClient redissonClient;

    @Autowired
    public RateLimiterAspect(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    @Before("@annotation(rateLimiter)")
    public void doBefore(JoinPoint point, RateLimiter rateLimiter) {
        int time = rateLimiter.time();
        int count = rateLimiter.count();

        String combineKey = getCombineKey(rateLimiter, point);
        try {
            RRateLimiter limiter = redissonClient.getRateLimiter(combineKey);
            Duration interval = Duration.ofSeconds(time);
            // trySetRate 只做 HSETNX，不覆盖已有配置也不重置许可状态；
            // keepAliveTime 与时间窗一致，限流空闲后由 Redis 自动清理配置与许可键。
            limiter.trySetRate(RateType.OVERALL, count, interval, interval);
            if (!limiter.tryAcquire()) {
                throw new ServiceException("访问过于频繁，请稍候再试");
            }
            long current = count - limiter.availablePermits();
            log.info("限制请求'{}',当前请求'{}',缓存key'{}'", count, current, combineKey);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("服务器限流异常，请稍候再试");
        }
    }

    public String getCombineKey(RateLimiter rateLimiter, JoinPoint point) {
        StringBuilder stringBuffer = new StringBuilder(rateLimiter.key());
        if (rateLimiter.limitType() == LimitType.IP) {
            stringBuffer.append(IpUtils.getIpAddr()).append("-");
        }
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        Class<?> targetClass = method.getDeclaringClass();
        stringBuffer.append(targetClass.getName()).append("-").append(method.getName());
        return stringBuffer.toString();
    }
}
