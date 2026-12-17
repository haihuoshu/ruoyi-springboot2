package com.github.haihuoshu.framework.redis;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.redisson.spring.cache.CacheConfig;
import org.redisson.spring.cache.RedissonSpringCacheManager;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.CachingConfigurerSupport;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * redis配置
 *
 * @author ruoyi
 */
@Configuration
@EnableCaching
@EnableConfigurationProperties(RedisProperties.class)
public class RedisConfig extends CachingConfigurerSupport {

    /**
     * Redisson 客户端
     * <p>
     * 直接使用 Redisson 原生 API 操作 Redis，不再创建/提供 RedisTemplate。
     * 连接参数沿用 spring.redis.*（host/port/database/password/username/timeout/connectTimeout/ssl），
     * 全局 codec 使用与缓存管理器一致的 {@link RedisJsonJacksonCodec}，保持原有 JSON 数据格式。
     */
    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient(RedisProperties redisProperties) {
        Config config = new Config();
        config.setCodec(RedisJsonJacksonCodec.INSTANCE);

        String protocol = redisProperties.isSsl() ? "rediss://" : "redis://";
        String address = StringUtils.hasText(redisProperties.getUrl())
                ? redisProperties.getUrl()
                : protocol + redisProperties.getHost() + ":" + redisProperties.getPort();

        SingleServerConfig serverConfig = config.useSingleServer()
                .setAddress(address)
                .setDatabase(redisProperties.getDatabase());
        if (StringUtils.hasText(redisProperties.getUsername())) {
            config.setUsername(redisProperties.getUsername());
        }
        if (StringUtils.hasText(redisProperties.getPassword())) {
            config.setPassword(redisProperties.getPassword());
        }
        if (StringUtils.hasText(redisProperties.getClientName())) {
            serverConfig.setClientName(redisProperties.getClientName());
        }
        if (redisProperties.getTimeout() != null) {
            serverConfig.setTimeout((int) redisProperties.getTimeout().toMillis());
        }
        if (redisProperties.getConnectTimeout() != null) {
            serverConfig.setConnectTimeout((int) redisProperties.getConnectTimeout().toMillis());
        }
        return Redisson.create(config);
    }

    /**
     * Spring Cache 的 Redisson 缓存管理器
     * <p>
     * 缓存名称即 Redisson map 名称（如 sys_dict、sys_config），field key 为 UTF-8 字符串，
     * value 使用 {@link RedisJsonJacksonCodec}（带类型信息与白名单）。
     * 未显式配置的缓存名称仍按原有行为动态创建，默认永不过期。
     * <p>
     * 按缓存名称配置 TTL：字典缓存保持原语义（永不过期，依赖写路径显式失效，
     * DictUtils 直读不回源，不可设置 TTL）；系统参数缓存设置 24 小时兜底 TTL，
     * 过期后由 @Cacheable / Cache.get(valueLoader) 回源重建。
     * <p>
     * 关闭 null 值缓存，对齐原 RedisCacheConfiguration#disableCachingNullValues 语义。
     */
    @Bean
    public RedissonSpringCacheManager cacheManager(RedissonClient redissonClient) {
        Map<String, CacheConfig> cacheConfigurations = new ConcurrentHashMap<>();
        cacheConfigurations.put(CacheConstants.SYS_DICT_CACHE_NAME, new CacheConfig(0, 0));
        cacheConfigurations.put(CacheConstants.SYS_CONFIG_CACHE_NAME,
                new CacheConfig(TimeUnit.HOURS.toMillis(24), 0));

        RedissonSpringCacheManager cacheManager = new RedissonSpringCacheManager(
                redissonClient, cacheConfigurations, RedisJsonJacksonCodec.INSTANCE);
        cacheManager.setAllowNullValues(false);
        return cacheManager;
    }
}
