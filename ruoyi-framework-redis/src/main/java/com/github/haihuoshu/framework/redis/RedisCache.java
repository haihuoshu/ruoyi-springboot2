package com.github.haihuoshu.framework.redis;

import org.redisson.api.*;
import org.redisson.api.options.KeysScanOptions;
import org.redisson.client.codec.Codec;
import org.redisson.codec.JsonJacksonCodec;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * redis 工具类（基于 RedissonClient 原生 API）
 *
 * @author ruoyi
 **/
@SuppressWarnings({"rawtypes", "unused"})
@Component
public class RedisCache {

    private static final Codec CODEC = JsonJacksonCodec.INSTANCE;

    @Resource
    private RedissonClient redissonClient;

    private <T> RBucket<T> getBucket(final String key) {
        return redissonClient.getBucket(key, CODEC);
    }

    private <T> RList<T> getList(final String key) {
        return redissonClient.getList(key, CODEC);
    }

    private <T> RSet<T> getSet(final String key) {
        return redissonClient.getSet(key, CODEC);
    }

    private <T> RMap<Object, T> getMap(final String key) {
        return redissonClient.getMap(key, CODEC);
    }

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key   缓存的键值
     * @param value 缓存的值
     */
    public <T> void setCacheObject(final String key, final T value) {
        this.<T>getBucket(key).set(value);
    }

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key      缓存的键值
     * @param value    缓存的值
     * @param timeout  时间
     * @param timeUnit 时间颗粒度
     */
    public <T> void setCacheObject(final String key, final T value, final Integer timeout, final TimeUnit timeUnit) {
        this.<T>getBucket(key).set(value, Duration.ofMillis(timeUnit.toMillis(timeout)));
    }

    /**
     * 设置有效时间
     *
     * @param key     Redis键
     * @param timeout 超时时间
     * @return true=设置成功；false=设置失败
     */
    public boolean expire(final String key, final long timeout) {
        return expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * 设置有效时间
     *
     * @param key     Redis键
     * @param timeout 超时时间
     * @param unit    时间单位
     * @return true=设置成功；false=设置失败
     */
    public boolean expire(final String key, final long timeout, final TimeUnit unit) {
        return redissonClient.getKeys().expire(Duration.ofMillis(unit.toMillis(timeout)), key) > 0;
    }

    /**
     * 获取有效时间
     *
     * @param key Redis键
     * @return 有效时间（秒；-1 永不过期，-2 键不存在）
     */
    public long getExpire(final String key) {
        long remainMillis = redissonClient.getKeys().remainTimeToLive(key);
        if (remainMillis <= 0) {
            return remainMillis;
        }
        return remainMillis / 1000;
    }

    /**
     * 判断 key是否存在
     *
     * @param key 键
     * @return true 存在 false不存在
     */
    public Boolean hasKey(String key) {
        return redissonClient.getKeys().countExists(key) > 0;
    }

    /**
     * 获得缓存的基本对象。
     *
     * @param key 缓存键值
     * @return 缓存键值对应的数据
     */
    public <T> T getCacheObject(final String key) {
        return this.<T>getBucket(key).get();
    }

    /**
     * 删除单个对象
     *
     * @param key 缓存的键值
     */
    public void deleteObject(final String key) {
        redissonClient.getKeys().delete(key);
    }

    /**
     * 删除集合对象
     *
     * @param collection 多个对象
     * @return 删除结果
     */
    public boolean deleteObject(final Collection collection) {
        if (collection == null || collection.isEmpty()) {
            return false;
        }
        List<String> keys = new ArrayList<>(collection.size());
        for (Object key : collection) {
            if (key != null) {
                keys.add(key.toString());
            }
        }
        if (keys.isEmpty()) {
            return false;
        }
        return redissonClient.getKeys().delete(keys.toArray(new String[0])) > 0;
    }

    /**
     * 缓存List数据
     *
     * @param key      缓存的键值
     * @param dataList 待缓存的List数据
     * @return 缓存的对象数量
     */
    public <T> long setCacheList(final String key, final List<T> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return 0;
        }
        this.<T>getList(key).addAll(dataList);
        return dataList.size();
    }

    /**
     * 获得缓存的list对象
     *
     * @param key 缓存的键值
     * @return 缓存键值对应的数据
     */
    public <T> List<T> getCacheList(final String key) {
        List<T> values = this.<T>getList(key).readAll();
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    /**
     * 缓存Set
     *
     * @param key     缓存键值
     * @param dataSet 缓存的数据
     * @return 缓存数据的 Redisson Set 对象
     */
    public <T> RSet<T> setCacheSet(final String key, final Set<T> dataSet) {
        RSet<T> set = this.getSet(key);
        if (dataSet != null && !dataSet.isEmpty()) {
            set.addAll(dataSet);
        }
        return set;
    }

    /**
     * 获得缓存的set
     *
     * @param key 缓存键值
     * @return 缓存的set对象
     */
    public <T> Set<T> getCacheSet(final String key) {
        Set<T> values = this.<T>getSet(key).readAll();
        return values == null ? new HashSet<>() : new HashSet<>(values);
    }

    /**
     * 缓存Map
     *
     * @param key     缓存键值
     * @param dataMap 待缓存的数据
     */
    public <T> void setCacheMap(final String key, final Map<String, T> dataMap) {
        if (dataMap != null) {
            this.<T>getMap(key).putAll(dataMap);
        }
    }

    /**
     * 获得缓存的Map
     *
     * @param key 缓存键值
     * @return 缓存的Map对象
     */
    public <T> Map<Object, T> getCacheMap(final String key) {
        Map<Object, T> entries = this.<T>getMap(key).readAllMap();
        return entries == null ? new LinkedHashMap<>() : new LinkedHashMap<>(entries);
    }

    /**
     * 往Hash中存入数据
     *
     * @param key   Redis键
     * @param hKey  Hash键
     * @param value 值
     */
    public <T> void setCacheMapValue(final String key, final String hKey, final T value) {
        this.<T>getMap(key).put(hKey, value);
    }

    /**
     * 获取Hash中的数据
     *
     * @param key  Redis键
     * @param hKey Hash键
     * @return Hash中的对象
     */
    public <T> T getCacheMapValue(final String key, final String hKey) {
        return this.<T>getMap(key).get(hKey);
    }

    /**
     * 获取多个Hash中的数据
     *
     * @param key   Redis键
     * @param hKeys Hash键集合
     * @return Hash对象集合
     */
    public <T> List<T> getMultiCacheMapValue(final String key, final Collection<Object> hKeys) {
        if (hKeys == null || hKeys.isEmpty()) {
            return new ArrayList<>();
        }
        RMap<Object, T> map = this.getMap(key);
        List<T> values = new ArrayList<>(hKeys.size());
        for (Object hKey : hKeys) {
            values.add(map.get(hKey));
        }
        return values;
    }

    /**
     * 删除Hash中的某条数据
     *
     * @param key  Redis键
     * @param hKey Hash键
     * @return 是否成功
     */
    public boolean deleteCacheMapValue(final String key, final String hKey) {
        RMap<String, Object> map = redissonClient.getMap(key, CODEC);
        return map.fastRemove(hKey) > 0;
    }

    /**
     * 获得缓存的基本对象列表
     *
     * @param pattern 字符串前缀
     * @return 对象列表
     */
    public Collection<String> keys(final String pattern) {
        Iterable<String> iterable = redissonClient.getKeys()
                .getKeys(KeysScanOptions.defaults().pattern(pattern));
        Set<String> result = new LinkedHashSet<>();
        if (iterable != null) {
            for (String key : iterable) {
                result.add(key);
            }
        }
        return result;
    }
}
