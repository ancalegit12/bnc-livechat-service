package com.bnc.livechat.server.util;

import com.google.common.util.concurrent.RateLimiter;

import java.util.concurrent.TimeUnit;

public class GuavaRateLimiterTest {

    public static void main(String[] args) {
        RateLimiter rateLimiter = RateLimiter.create(5d);
        System.out.println(rateLimiter.acquire(50));
        System.out.println(rateLimiter.acquire(1));


//        RateLimiter rateLimiter2 = RateLimiter.create(5d,1, TimeUnit.SECONDS);
    }
}
