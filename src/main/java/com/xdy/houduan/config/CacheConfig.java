package com.xdy.houduan.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.support.AbstractCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;
import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * 双重缓存配置：Caffeine(L1) + Redis(L2)
 *
 * L1: Caffeine 本地缓存 - 进程内访问，微秒级响应
 * L2: Redis 分布式缓存 - 跨进程共享，毫秒级响应
 *
 * 当Redis可用时，启用Caffeine+Redis双重缓存
 * 当Redis不可用时，自动降级为Caffeine单级缓存
 */
@Configuration
@EnableCaching
public class CacheConfig {

    private static final Logger log = LoggerFactory.getLogger(CacheConfig.class);

    /**
     * 统一缓存管理器：Caffeine(L1) + Redis(L2) 双重缓存
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        return new TwoLevelCacheManager(connectionFactory);
    }

    /**
     * 两级缓存管理器
     * L1 = Caffeine（本地）
     * L2 = Redis（远程）
     * 查询时先查L1，未命中再查L2并回填L1
     * 写入时同时写L1和L2
     */
    private class TwoLevelCacheManager extends AbstractCacheManager {

        private final RedisCacheManager redisCacheManager;

        TwoLevelCacheManager(RedisConnectionFactory connectionFactory) {
            RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                    .entryTtl(Duration.ofMinutes(30))
                    .serializeValuesWith(RedisSerializationContext.SerializationPair
                            .fromSerializer(new GenericJackson2JsonRedisSerializer()));

            this.redisCacheManager = RedisCacheManager.builder(connectionFactory)
                    .cacheDefaults(config)
                    .build();
            log.info("Redis L2 缓存管理器已创建");
        }

        @Override
        protected Collection<org.springframework.cache.Cache> loadCaches() {
            return java.util.Collections.emptyList();
        }

        @Override
        public org.springframework.cache.Cache getCache(String name) {
            return new TwoLevelCache(name);
        }

        /**
         * 两级缓存实现
         */
        private class TwoLevelCache implements org.springframework.cache.Cache {

            private final String name;
            private final Cache<Object, Object> localCache;
            private volatile boolean redisAvailable = true;

            TwoLevelCache(String name) {
                this.name = name;
                this.localCache = Caffeine.newBuilder()
                        .maximumSize(100)
                        .expireAfterWrite(120, TimeUnit.SECONDS)
                        .build();
            }

            @Override
            public String getName() {
                return name;
            }

            @Override
            public Object getNativeCache() {
                return this;
            }

            @Override
            public ValueWrapper get(Object key) {
                // L1: 查本地缓存
                Object value = localCache.getIfPresent(key);
                if (value != null) {
                    return toValueWrapper(value);
                }

                // L2: 查Redis缓存
                if (redisAvailable) {
                    try {
                        org.springframework.cache.Cache redisCache = redisCacheManager.getCache(name);
                        if (redisCache != null) {
                            ValueWrapper wrapper = redisCache.get(key);
                            if (wrapper != null) {
                                value = wrapper.get();
                                localCache.put(key, value);
                                return toValueWrapper(value);
                            }
                        }
                    } catch (Exception e) {
                        log.warn("Redis L2 缓存读取失败，降级为Caffeine单级缓存: {}", e.getMessage());
                        redisAvailable = false;
                    }
                }
                return null;
            }

            @Override
            @SuppressWarnings("unchecked")
            public <T> T get(Object key, Class<T> type) {
                ValueWrapper wrapper = get(key);
                if (wrapper != null && type.isInstance(wrapper.get())) {
                    return (T) wrapper.get();
                }
                return null;
            }

            @Override
            @SuppressWarnings("unchecked")
            public <T> T get(Object key, java.util.concurrent.Callable<T> valueLoader) {
                Object value = localCache.getIfPresent(key);
                if (value != null) {
                    return (T) value;
                }
                if (redisAvailable) {
                    try {
                        org.springframework.cache.Cache redisCache = redisCacheManager.getCache(name);
                        if (redisCache != null) {
                            ValueWrapper wrapper = redisCache.get(key);
                            if (wrapper != null) {
                                value = wrapper.get();
                                localCache.put(key, value);
                                return (T) value;
                            }
                        }
                    } catch (Exception e) {
                        log.warn("Redis L2 缓存读取失败，降级为Caffeine单级缓存: {}", e.getMessage());
                        redisAvailable = false;
                    }
                }
                try {
                    value = valueLoader.call();
                    put(key, value);
                    return (T) value;
                } catch (Exception e) {
                    throw new ValueRetrievalException(key, valueLoader, e);
                }
            }

            @Override
            public void put(Object key, Object value) {
                // 写L1
                localCache.put(key, value);

                // 写L2
                if (redisAvailable) {
                    try {
                        org.springframework.cache.Cache redisCache = redisCacheManager.getCache(name);
                        if (redisCache != null) {
                            redisCache.put(key, value);
                        }
                    } catch (Exception e) {
                        log.warn("Redis L2 缓存写入失败: {}", e.getMessage());
                        redisAvailable = false;
                    }
                }
            }

            @Override
            public void evict(Object key) {
                // 清L1
                localCache.invalidate(key);

                // 清L2
                if (redisAvailable) {
                    try {
                        org.springframework.cache.Cache redisCache = redisCacheManager.getCache(name);
                        if (redisCache != null) {
                            redisCache.evict(key);
                        }
                    } catch (Exception e) {
                        log.warn("Redis L2 缓存清除失败: {}", e.getMessage());
                        redisAvailable = false;
                    }
                }
            }

            @Override
            public void clear() {
                // 清L1
                localCache.invalidateAll();

                // 清L2
                if (redisAvailable) {
                    try {
                        org.springframework.cache.Cache redisCache = redisCacheManager.getCache(name);
                        if (redisCache != null) {
                            redisCache.clear();
                        }
                    } catch (Exception e) {
                        log.warn("Redis L2 缓存清空失败: {}", e.getMessage());
                        redisAvailable = false;
                    }
                }
            }

            private ValueWrapper toValueWrapper(Object value) {
                return () -> value;
            }
        }
    }
}
