package com.bnc.livechat.server.mq;

import com.akulaku.platform.components.mq.annotations.AlMQProducer;
import com.akulaku.platform.components.mq.common.producer.AlMessageProducer;
import com.akulaku.platform.components.mq.common.producer.MQSMessage;
import com.akulaku.platform.components.mq.common.producer.MessageSendResult;
import com.akulaku.platform.components.mq.constants.MQType;
import com.bnc.livechat.api.constant.MqConstant;
import com.bnc.livechat.api.dto.open.BatchAddFriendsRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author: zouxy@akulaku.com
 * @date: 2021/7/26
 */
@Component
@Slf4j
public class AddFriendEventSender {

    @AlMQProducer(producerGroup = MqConstant.ADD_FRIEND_EVENT_GROUP, mqType = MQType.ROCKETMQ)
    private AlMessageProducer producer;

    public void sendMessageAsync(String message) {
        producer.sendMessageAsync(new MQSMessage(MqConstant.ADD_FRIEND_EVENT_TOPIC, message),
                sendResult -> log(MqConstant.ADD_FRIEND_EVENT_TOPIC, sendResult));
    }

    private void log(String topic, MessageSendResult sendResult) {
        log.info("send message to topic {} completed, result:{}, err:{}",
                topic, sendResult.getMessageStatus(), sendResult.getE());
    }

    public void sendBatchAddFriendsMessageAsync(String message) {
        producer.sendMessageAsync(new MQSMessage(MqConstant.BATCH_ADD_FRIEND_EVENT_TOPIC, message),
                sendResult -> log(MqConstant.BATCH_ADD_FRIEND_EVENT_GROUP, sendResult));
    }

    public void sendBatchAddFriendsInternalMessage(BatchAddFriendsRequest message) {
        MessageSendResult result = producer.sendMessage(new MQSMessage(MqConstant.BATCH_ADD_FRIENDS_INTERNAL_TOPIC, message));
        log.info("send message to topic {} completed, result:{}, err:{}",
                MqConstant.BATCH_ADD_FRIENDS_INTERNAL_TOPIC, result.getMessageStatus(), result.getE());

    }
}