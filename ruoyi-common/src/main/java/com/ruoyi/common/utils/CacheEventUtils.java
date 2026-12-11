package com.ruoyi.common.utils;

import com.ruoyi.common.event.CacheChangeEvent;
import com.ruoyi.common.utils.spring.SpringUtils;
import org.springframework.context.ApplicationEventPublisher;

/**
 * 缓存变更事件发布工具类
 * <p>
 * 业务写路径经本工具类发布缓存变更事件，由监听器在事务提交后（无事务时立即）执行缓存维护，
 * 保证事务回滚时不触碰缓存。事件发布器经 SpringUtils 懒加载获取。
 *
 * @author haihuoshu
 */
public class CacheEventUtils {
    /**
     * 发布写入缓存事件
     *
     * @param cacheName 缓存名称
     * @param key       缓存键
     * @param value     缓存值
     */
    public static void put(String cacheName, Object key, Object value) {
        publishEvent(CacheChangeEvent.put(cacheName, key, value));
    }

    /**
     * 发布驱逐缓存项事件
     *
     * @param cacheName 缓存名称
     * @param key       缓存键
     */
    public static void evict(String cacheName, Object key) {
        publishEvent(CacheChangeEvent.evict(cacheName, key));
    }

    /**
     * 发布清空缓存事件
     *
     * @param cacheName 缓存名称
     */
    public static void evictAll(String cacheName) {
        publishEvent(CacheChangeEvent.evictAll(cacheName));
    }

    /**
     * 发布缓存变更事件
     *
     * @param event 缓存变更事件
     */
    private static void publishEvent(CacheChangeEvent event) {
        SpringUtils.getBean(ApplicationEventPublisher.class).publishEvent(event);
    }
}
