package com.example.wms.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * 缓存管理工具类
 * 用于简化Redis缓存的操作
 */
@Component
@ConditionalOnProperty(name = "spring.redis.enabled", havingValue = "true", matchIfMissing = false)
public class CacheManager {
    
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    
    private ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 设置缓存
     */
    public <T> void set(String key, T value, int expireTime) {
        try {
            if (stringRedisTemplate != null) {
                String jsonValue = objectMapper.writeValueAsString(value);
                stringRedisTemplate.opsForValue().set(key, jsonValue, expireTime, TimeUnit.MINUTES);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 获取缓存
     */
    public <T> T get(String key, Class<T> clazz) {
        try {
            if (stringRedisTemplate != null) {
                String jsonValue = stringRedisTemplate.opsForValue().get(key);
                if (jsonValue != null) {
                    return objectMapper.readValue(jsonValue, clazz);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * 删除缓存
     */
    public void delete(String key) {
        try {
            if (stringRedisTemplate != null) {
                stringRedisTemplate.delete(key);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 批量删除缓存
     */
    public void deletePattern(String pattern) {
        try {
            if (stringRedisTemplate != null) {
                stringRedisTemplate.delete(stringRedisTemplate.keys(pattern));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 检查缓存是否存在
     */
    public boolean exists(String key) {
        try {
            if (stringRedisTemplate != null) {
                return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * 延长缓存过期时间
     */
    public void expire(String key, int expireTime) {
        try {
            if (stringRedisTemplate != null) {
                stringRedisTemplate.expire(key, expireTime, TimeUnit.MINUTES);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
