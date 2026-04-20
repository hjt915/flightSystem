package com.flightbooking.flight.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 基于Redis的分布式锁工具类
 * 用于解决航班座位并发操作导致的超卖问题
 * 通过Redis的SETNX命令实现互斥锁，确保同一航班同一舱位的操作排队执行
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class RedisDistributedLock {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 构造函数注入StringRedisTemplate
     *
     * @param stringRedisTemplate Redis模板对象
     */
    public RedisDistributedLock(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 尝试获取分布式锁
     * 使用SETNX命令实现原子性操作，只有当key不存在时才能设置成功
     *
     * @param lockKey 锁的键名，格式：lock:seat:{flightId}:{seatClass}
     * @param requestId 请求标识，用于释放锁时验证（防止误释放其他线程的锁）
     * @param expireTime 锁的过期时间，防止死锁
     * @param timeUnit 时间单位
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey, String requestId, long expireTime, TimeUnit timeUnit) {
        try {
            // SETNX命令：当key不存在时才设置值，同时设置过期时间
            // Redis 2.6.12+ 支持 SET key value NX EX seconds 原子操作
            Boolean success = stringRedisTemplate.opsForValue()
                    .setIfAbsent(lockKey, requestId, expireTime, timeUnit);
            
            if (Boolean.TRUE.equals(success)) {
                log.info("获取分布式锁成功：lockKey={}, requestId={}", lockKey, requestId);
                return true;
            } else {
                log.warn("获取分布式锁失败：lockKey={}, requestId={}", lockKey, requestId);
                return false;
            }
        } catch (Exception e) {
            log.error("获取分布式锁异常：lockKey={}", lockKey, e);
            return false;
        }
    }

    /**
     * 释放分布式锁
     * 使用Lua脚本保证原子性：先验证requestId是否匹配，匹配才删除key
     * 防止误释放其他线程持有的锁
     *
     * @param lockKey 锁的键名
     * @param requestId 请求标识，必须与获取锁时一致
     * @return 是否释放成功
     */
    public boolean releaseLock(String lockKey, String requestId) {
        try {
            // Lua脚本保证原子性操作
            // 脚本逻辑：如果key存在且值等于requestId，则删除key，返回1；否则返回0
            String luaScript = 
                    "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                    "    return redis.call('del', KEYS[1]) " +
                    "else " +
                    "    return 0 " +
                    "end";
            
            Long result = stringRedisTemplate.execute(
                    new org.springframework.data.redis.core.script.DefaultRedisScript<>(luaScript, Long.class),
                    java.util.Collections.singletonList(lockKey),
                    requestId
            );
            
            if (result != null && result > 0) {
                log.info("释放分布式锁成功：lockKey={}, requestId={}", lockKey, requestId);
                return true;
            } else {
                log.warn("释放分布式锁失败（锁已过期或被其他线程释放）：lockKey={}, requestId={}", lockKey, requestId);
                return false;
            }
        } catch (Exception e) {
            log.error("释放分布式锁异常：lockKey={}", lockKey, e);
            return false;
        }
    }

    /**
     * 生成座位操作锁的键名
     * 格式：lock:seat:{flightId}:{seatClass}
     * 例如：lock:seat:123:ECONOMY 表示航班123的经济舱锁
     *
     * @param flightId 航班ID
     * @param seatClass 舱位等级（ECONOMY/BUSINESS/FIRST）
     * @return 锁的键名
     */
    public static String generateSeatLockKey(Long flightId, String seatClass) {
        return String.format("lock:seat:%s:%s", flightId, seatClass.toUpperCase());
    }
}
