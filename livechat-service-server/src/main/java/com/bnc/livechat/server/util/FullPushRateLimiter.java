package com.bnc.livechat.server.util;

import com.google.common.util.concurrent.RateLimiter;

public class FullPushRateLimiter {

    private static RateLimiter rateLimiter = RateLimiter.create(0.1);

    public static boolean tryAcquire(){
        return rateLimiter.tryAcquire();
    }
}
