package com.github.haihuoshu.framework.redis;

import lombok.Getter;

/**
 * 缓存变更事件
 * <p>
 * 业务写路径发布该事件，由监听器在事务提交后（无事务时立即）执行缓存维护，
 * 保证事务回滚时不触碰缓存。事件按发布顺序依次消费。
 *
 * @author haihuoshu
 */
@Getter
public class CacheChangeEvent {

    /**
     * 缓存操作类型
     */
    public enum Operation {
        /**
         * 写入单个缓存项
         */
        PUT,
        /**
         * 驱逐单个缓存项
         */
        EVICT,
        /**
         * 清空整个缓存（key 为空）
         */
        EVICT_ALL
    }

    /**
     * 缓存名称
     */
    private final String cacheName;

    /**
     * 缓存键（EVICT_ALL 时为空）
     */
    private final Object key;

    /**
     * 缓存值（仅 PUT 使用）
     */
    private final Object value;

    /**
     * 操作类型
     */
    private final Operation operation;

    private CacheChangeEvent(String cacheName, Object key, Object value, Operation operation) {
        this.cacheName = cacheName;
        this.key = key;
        this.value = value;
        this.operation = operation;
    }

    /**
     * 构造写入缓存项事件
     *
     * @param cacheName 缓存名称
     * @param key       缓存键
     * @param value     缓存值
     * @return 缓存变更事件
     */
    public static CacheChangeEvent put(String cacheName, Object key, Object value) {
        return new CacheChangeEvent(cacheName, key, value, Operation.PUT);
    }

    /**
     * 构造驱逐缓存项事件
     *
     * @param cacheName 缓存名称
     * @param key       缓存键
     * @return 缓存变更事件
     */
    public static CacheChangeEvent evict(String cacheName, Object key) {
        return new CacheChangeEvent(cacheName, key, null, Operation.EVICT);
    }

    /**
     * 构造清空缓存事件
     *
     * @param cacheName 缓存名称
     * @return 缓存变更事件
     */
    public static CacheChangeEvent evictAll(String cacheName) {
        return new CacheChangeEvent(cacheName, null, null, Operation.EVICT_ALL);
    }

}
