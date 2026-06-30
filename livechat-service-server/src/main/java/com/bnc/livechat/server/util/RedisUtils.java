package com.bnc.livechat.server.util;

import com.bnc.neith.cache.redis.RedisManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Set;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/4/1814:18
 */
@Service
@Slf4j
public class RedisUtils extends RedisManager {
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取list缓存的长度
     *
     * @param key 键
     * @return Long
     */
    public Long zSetGetSize(String key) {
        try {
            return redisTemplate.opsForZSet().size(key);
        } catch (Exception e) {
            log.error("redist zSetGetSize error", e);
            return 0L;
        }
    }

    /**
     * 添加值为value的
     *
     * @param key    键
     * @param score  分数
     * @return 添加的个数
     */
    public Boolean zSetAdd(String key, Object value, double score) {
        try {
            return redisTemplate.opsForZSet().add(key, value, score);
        } catch (Exception e) {
            log.error("redist zSetAdd error", e);
            return false;
        }
    }

    /**
     * 添加值为value的
     *
     * @param key    键
     * @param value  值
     * @return 添加的个数
     */
    public Long zSetAdd(String key, Set<ZSetOperations.TypedTuple<Object>> value) {
        try {
            return redisTemplate.opsForZSet().add(key, value);
        } catch (Exception e) {
            log.error("redist zSetAdd error", e);
            return 0L;
        }
    }

    /**
     * 倒序获取集合
     * @param key
     * @param start
     * @param stop
     * @return
     */
    public Set<Object> zSetReverseRange(String key, long start, long stop){
        return redisTemplate.opsForZSet().reverseRange(key, start, stop);
    }

}
