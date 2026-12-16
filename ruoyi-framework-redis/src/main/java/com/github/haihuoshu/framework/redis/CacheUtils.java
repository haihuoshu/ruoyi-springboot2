package com.github.haihuoshu.framework.redis;

import com.ruoyi.common.utils.spring.SpringUtils;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import java.util.concurrent.Callable;

/**
 * Spring Cache 缓存工具类
 * <p>
 * 封装 CacheManager 直操作，bean 经 SpringUtils 懒加载获取，避免启动顺序问题。
 * 写操作（put/evict/clear）仅在缓存变更监听器内使用（事务提交后执行）；
 * 业务写路径请使用 CacheEventUtils 发布事件，保证事务回滚时不触碰缓存。
 *
 * @author haihuoshu
 */
public class CacheUtils {
    /**
     * 获取缓存值
     *
     * @param cacheName 缓存名称
     * @param key       缓存键
     * @param <T>       缓存值类型
     * @return 缓存值，缓存不存在或未命中时返回 null
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(String cacheName, Object key) {
        Cache cache = getCache(cacheName);
        if (cache == null) {
            return null;
        }
        Cache.ValueWrapper wrapper = cache.get(key);
        return wrapper == null ? null : (T) wrapper.get();
    }

    /**
     * 获取缓存值，未命中时通过 valueLoader 回源加载并写入缓存（回源结果为 null 不缓存）
     *
     * @param cacheName   缓存名称
     * @param key         缓存键
     * @param valueLoader 回源加载器
     * @param <T>         缓存值类型
     * @return 缓存值
     */
    public static <T> T get(String cacheName, Object key, Callable<T> valueLoader) {
        Cache cache = getCache(cacheName);
        if (cache == null) {
            return null;
        }
        return cache.get(key, valueLoader);
    }

    /**
     * 写入缓存
     *
     * @param cacheName 缓存名称
     * @param key       缓存键
     * @param value     缓存值
     */
    public static void put(String cacheName, Object key, Object value) {
        getCache(cacheName).put(key, value);
    }

    /**
     * 驱逐缓存项
     *
     * @param cacheName 缓存名称
     * @param key       缓存键
     */
    public static void evict(String cacheName, Object key) {
        getCache(cacheName).evict(key);
    }

    /**
     * 清空缓存
     *
     * @param cacheName 缓存名称
     */
    public static void clear(String cacheName) {
        getCache(cacheName).clear();
    }

    /**
     * 获取缓存（懒加载获取 CacheManager，RedisCacheManager 对未显式配置的名称会动态创建）
     *
     * @param cacheName 缓存名称
     * @return 缓存
     */
    private static Cache getCache(String cacheName) {
        return SpringUtils.getBean(CacheManager.class).getCache(cacheName);
    }
}
