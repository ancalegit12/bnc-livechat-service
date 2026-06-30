package com.bnc.livechat.server.util;

import com.google.common.util.concurrent.RateLimiter;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 限流工具
 * @author huangying1
 */
public class GuavaRateLimiter {

	public static ConcurrentHashMap<String, RateLimiter> resourceRateLimiter = new ConcurrentHashMap<>();

	public final static String BATCH_ADD_FRIENDS = "batchAddFriends";


	/**
	 *  初始化限流工具RateLimiter
	 */
	static {
		/**
		 *   key : 要限制的名称 value ： qps/tps
		 */
		createResourceRateLimiter(BATCH_ADD_FRIENDS, 100);
	}

	public static void createResourceRateLimiter(String resource, double qps) {
		if (resourceRateLimiter.contains(resource)) {
			resourceRateLimiter.get(resource).setRate(qps);
		} else {
			// 创建限流工具，每秒发出5个令牌指令
			RateLimiter rateLimiter = RateLimiter.create(qps);
			resourceRateLimiter.putIfAbsent(resource, rateLimiter);

		}

	}
}