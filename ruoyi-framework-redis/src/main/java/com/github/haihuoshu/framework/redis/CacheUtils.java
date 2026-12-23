package com.github.haihuoshu.framework.redis;

import com.ruoyi.common.utils.spring.SpringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import java.util.Objects;
import java.util.concurrent.Callable;

/**
 * Spring Cache 缓存工具类
 *
 * @author haihuoshu
 */
@Slf4j
public class CacheUtils {

    /**
     * Spring Cache 管理器
     */
    private static final CacheManager CACHE_MANAGER = SpringUtils.getBean(CacheManager.class);

    /**
     * 获取缓存实例
     *
     * @param name 缓存名称
     * @return 缓存实例
     */
    private static Cache getCache(String name) {
        Cache cache = CACHE_MANAGER.getCache(name);
        if (Objects.isNull(cache)) {
            log.warn("Cache '{}' does not exist.", name);
        }
        return cache;
    }

    /**
     * 获取缓存值，未命中时通过 valueLoader 回源加载并写入缓存（回源结果为 null 不缓存）
     *
     * @param name        缓存名称
     * @param key         缓存键
     * @param valueLoader 回源加载器
     * @param <T>         缓存值类型
     * @return 缓存值
     */
    public static <T> T get(String name, Object key, Callable<T> valueLoader) {
        Cache cache = getCache(name);
        if (Objects.isNull(cache)) {
            return null;
        }
        return cache.get(key, valueLoader);
    }

    /**
     * 写入缓存
     *
     * @param name  缓存名称
     * @param key   缓存键
     * @param value 缓存值
     */
    public static void put(String name, Object key, Object value) {
        Cache cache = getCache(name);
        if (Objects.isNull(cache)) {
            return;
        }
        cache.put(key, value);
    }

    /**
     * 驱逐缓存项
     *
     * @param name 缓存名称
     * @param key  缓存键
     */
    public static void evict(String name, Object key) {
        Cache cache = getCache(name);
        if (Objects.isNull(cache)) {
            return;
        }
        cache.evict(key);
    }

    /**
     * 清空缓存
     *
     * @param name 缓存名称
     */
    public static void clear(String name) {
        Cache cache = getCache(name);
        if (Objects.isNull(cache)) {
            return;
        }
        cache.clear();
    }

}
