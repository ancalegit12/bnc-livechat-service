package com.bnc.livechat.server.mq.listener;

import com.akulaku.platform.components.mq.annotations.AlMQConsumer;
import com.akulaku.platform.components.mq.common.consumer.MQMessageResponse;
import com.akulaku.platform.components.mq.constants.MQMessageStatus;
import com.akulaku.platform.components.mq.constants.MQType;
import com.bnc.livechat.api.constant.MqConstant;
import com.bnc.livechat.api.dto.open.BatchAddFriendsRequest;
import com.bnc.livechat.api.service.FriendService;
import com.bnc.livechat.server.util.GuavaRateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class BatchAddFriendsListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(BatchAddFriendsListener.class);

    @Resource
    private FriendService friendService;

    @Value("${batch.add.friends.disabled:false}")
    private boolean batchAddFriendsDisabled;

    @AlMQConsumer(topic = MqConstant.BATCH_ADD_FRIENDS_INTERNAL_TOPIC, consumerGroup = MqConstant.BATCH_ADD_FRIENDS_INTERNAL_GROUP, mqType = MQType.ROCKETMQ)
    public MQMessageStatus handleMessage(MQMessageResponse<BatchAddFriendsRequest> request) {
        LOGGER.info("Receiving Batch adding friends message:{}", request.getMsgs());
        if (batchAddFriendsDisabled) {
            return MQMessageStatus.SUCCESS;
        }

        if (!GuavaRateLimiter.resourceRateLimiter.get(GuavaRateLimiter.BATCH_ADD_FRIENDS).tryAcquire(10, TimeUnit.SECONDS)) {
            LOGGER.error("Batch adding friends rate limit reached, message:{}", request.getMsgs());
            return MQMessageStatus.FAILED;
        }

        return friendService.addFriends(request.getMsgs()).resultIsSuccess() ?
                MQMessageStatus.SUCCESS : MQMessageStatus.FAILED;
    }
}
