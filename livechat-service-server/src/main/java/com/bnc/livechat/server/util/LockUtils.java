package com.bnc.livechat.server.util;

import com.bnc.neith.cache.redis.util.RedisLockUtil;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;


/**
 * @author zouxy@akulaku.com
 * @description 锁工具类
 */
public class LockUtils {

    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(LockUtils.class);

    public static Boolean tryLock(RedisTemplate<String, Object> redis, String lockKey, String requestId, int lockTimeInSecond,
                                  Runnable runnable) {
        if (RedisLockUtil.tryLock(redis, lockKey, requestId, lockTimeInSecond)) {
            try {
                runnable.run();
            } catch (Throwable t) {
                LOGGER.error("Running errors", t);
                return false;
            } finally {
                RedisLockUtil.releaseLock(redis, lockKey, requestId);
            }
            return true;
        } else {
            return false;
        }
    }

}
