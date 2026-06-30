package com.bnc.livechat.server.util;

import com.akulaku.chat.service.api.client.IFullPushService;
import com.akulaku.chat.service.api.client.IGroupService;
import com.akulaku.chat.service.api.client.ITxService;
import com.akulaku.chat.service.api.domain.vo.fullpush.ImPushRequest;
import com.akulaku.chat.service.api.domain.vo.group.SendGroupCustomMsgRequest;
import com.akulaku.chat.service.api.domain.vo.message.BusinessMessageRequest;
import com.akulaku.chat.service.api.domain.vo.message.OfflinePushInfo;
import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.bnc.livechat.api.constant.ImErrorCode;
import com.bnc.livechat.server.common.ApplicationContextProvider;
import com.bnc.livechat.server.dispatcher.DispatchResult;
import com.google.common.base.Preconditions;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static com.bnc.livechat.api.constant.FieldConstants.DO_NOT_PUSH_OFFLINE;
import static com.bnc.livechat.api.exception.ErrorCode.SEND_MSG_FAILED;
import static com.bnc.livechat.server.constant.RedisKeys.MESSAGE_KEY_PREFIX;

/**
 * @description: 发送消息工具类
 * @author: zouxy@akulaku.com
 * @date: 2021/7/28
 */
public class LivechatMessageUtils {
    /**
     * max value of unsigned 32 bits int
     */
    private static final long MAX_RANDOM = 4294967295L;
    private static final Logger LOGGER = LoggerFactory.getLogger(LivechatMessageUtils.class);

    public static ALResponse<?> sendMessageWithRetries(BusinessMessageRequest request, int maxRetries, int intervalInMilli) {
        ensureMsgIdempotency(request);
        ITxService iTxService = ApplicationContextProvider.getDubboBean(ITxService.class);
        Instant start = Instant.now();
        AtomicReference<ALResponse<?>> response = new AtomicReference<>();

        PollerUtils.poll(maxRetries, intervalInMilli, () -> {
            try {
                response.set(Optional.ofNullable(iTxService).map(x -> x.sendBusinessMessageSync(request)).orElse(ALResponse.error(SEND_MSG_FAILED)));

                if (Objects.isNull(response.get()) || !response.get().resultIsSuccess()) {
                    LOGGER.error("Send message errors,request -> {},response -> {}", request, response.get());
                    pauseWhileRequestLimitExceeded(response.get());
                }

                return response.get().resultIsSuccess();
            } catch (Throwable t) {
                LOGGER.error("Send message errors,retry soon", t);
                ALResponse<?> error = ALResponse.error("-1", t.getMessage());
                response.set(error);
                return false;
            }
        });

        LOGGER.info("Send message takes {} ms,request -> {},response -> {}", Duration.between(start, Instant.now()).toMillis(), request, response.get());
        return response.get();
    }

    public static ALResponse<?> fullPushMessageWithRetries(ImPushRequest request, int maxRetries, int intervalInMilli) {
        IFullPushService fullPushService = ApplicationContextProvider.getDubboBean(IFullPushService.class);
        Instant start = Instant.now();
        AtomicReference<ALResponse<?>> response = new AtomicReference<>();

        PollerUtils.poll(maxRetries, intervalInMilli, () -> {
            try {
                response.set(Optional.ofNullable(fullPushService).map(x -> x.imPush(request)).orElse(ALResponse.error(SEND_MSG_FAILED)));

                if (Objects.isNull(response.get()) || !response.get().resultIsSuccess()) {
                    LOGGER.error("Full push message errors,request -> {},response -> {}", request, response.get());
                    pauseWhileRequestLimitExceeded(response.get());
                }

                return response.get().resultIsSuccess();
            } catch (Throwable t) {
                LOGGER.error("Full push message errors,abort retries", t);
                ALResponse<?> error = ALResponse.error("-1", t.getMessage());
                response.set(error);
                return true;
            }
        });

        LOGGER.info("Full push message takes {} ms,request -> {},response -> {}", Duration.between(start, Instant.now()).toMillis(), request, response.get());
        return response.get();
    }


    /**
     * @description: 发送群自定义消息
     * @author: zouxy@akulaku.com
     */
    public static ALResponse<?> sendGroupMessageWithRetries(SendGroupCustomMsgRequest request, int maxRetries, int intervalInMilli) {
        ensureGroupMsgIdempotency(request);
        if (Objects.isNull(request.getIsStore())) {
            request.setIsStore(1);
        }
        IGroupService iGroupService = ApplicationContextProvider.getDubboBean(IGroupService.class);
        Instant start = Instant.now();
        AtomicReference<ALResponse<?>> response = new AtomicReference<>();

        PollerUtils.poll(maxRetries, intervalInMilli, () -> {
            try {
                response.set(Optional.ofNullable(iGroupService).map(x -> x.sendGroupCustomMsg(request)).orElse(ALResponse.error(SEND_MSG_FAILED)));

                if (Objects.isNull(response.get()) || !response.get().resultIsSuccess()) {
                    LOGGER.error("Send group message errors,request -> {},response -> {}", request, response.get());
                }

                return response.get().resultIsSuccess();
            } catch (Throwable t) {
                LOGGER.error("Send group message errors,retry soon", t);
                ALResponse<?> error = ALResponse.error("-1", t.getMessage());
                response.set(error);
                return false;
            }
        });

        LOGGER.info("Send group message took {} ms,request -> {},response -> {}", Duration.between(start, Instant.now()).toMillis(), request, response.get());
        return response.get();
    }

    private static void pauseWhileRequestLimitExceeded(ALResponse<?> response) {
        if (StringUtils.equals(response.getCode(), ImErrorCode.REQUEST_LIMIT_EXCEEDED)) {
            try {
                TimeUnit.SECONDS.sleep(1);
            } catch (InterruptedException ignored) {
            }
        }
    }

    /**
     * @description: 保存消息
     * @return: boolean
     * @date: 2021/10/20
     */
    public static boolean saveUniqueMessage(String key, String value, long expiration, RedisTemplate<String, Object> redisTemplate) {
        try {
            boolean saved = Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(MESSAGE_KEY_PREFIX + key, value, expiration, TimeUnit.SECONDS));
            if (!saved) {
                LOGGER.error("Failed to set unique message key {}", key);
            }
            return saved;
        } catch (Throwable t) {
            LOGGER.error("Save unique message errors", t);
            return false;
        }
    }

    /**
     * @param: key 消息唯一标识
     * @description: 判断消息是否唯一，幂等处理
     * @return: boolean
     * @date: 2021/10/20
     */
    public static boolean isDuplicateMessage(String key, RedisTemplate<String, Object> redisTemplate) {
        try {
            return Objects.nonNull(redisTemplate.opsForValue().get(MESSAGE_KEY_PREFIX + key));
        } catch (Throwable t) {
            LOGGER.error("Validate message duplication errors", t);
            return false;
        }
    }

    /**
     * @param: request
     * @description: 设置单聊消息请求参数，保证消息幂等
     * @author: zouxy@akulaku.com
     * @date: 2022/1/13
     */
    private static void ensureMsgIdempotency(BusinessMessageRequest request) {
        Preconditions.checkArgument(Objects.nonNull(request));
        if (Objects.isNull(request.getSeq())) {
            request.setSeq(Instant.now().getEpochSecond());
        }
        if (Objects.isNull(request.getRandom())) {
            request.setRandom(ThreadLocalRandom.current().nextLong(0, MAX_RANDOM));
        }
        if (Objects.isNull(request.getSendTime())) {
            request.setSendTime(Instant.now().toEpochMilli());
        }
    }

    /**
     * @param: request
     * @description: 设置群聊消息请求参数，保证消息幂等
     * @author: zouxy@akulaku.com
     * @date: 2022/1/13
     */
    private static void ensureGroupMsgIdempotency(SendGroupCustomMsgRequest request) {
        Preconditions.checkArgument(Objects.nonNull(request));
        if (Objects.isNull(request.getRandom())) {
            long random = ThreadLocalRandom.current().nextLong(0, (long) (MAX_RANDOM * 0.25));
            random += Instant.now().getEpochSecond();
            request.setRandom(random);
        }

        if (Objects.isNull(request.getSendTime())) {
            request.setSendTime(Instant.now().toEpochMilli());
        }
    }

    public static OfflinePushInfo doNotPushOffline() {
        OfflinePushInfo offlinePushInfo = new OfflinePushInfo();
        offlinePushInfo.setPushFlag(DO_NOT_PUSH_OFFLINE);
        return offlinePushInfo;
    }

    public static DispatchResult wrapDispatchResult(ALResponse response) {
        if (Objects.isNull(response)) {
            return new DispatchResult(false, "");
        }

        if (response.resultIsSuccess()) {
            return DispatchResult.SUCCESS;
        } else {
            return new DispatchResult(false, response.getCode());
        }
    }

    public static String genMessageId() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }
}
