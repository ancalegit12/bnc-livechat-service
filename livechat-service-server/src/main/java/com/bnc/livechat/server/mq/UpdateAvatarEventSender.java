package com.bnc.livechat.server.mq;

import com.akulaku.platform.components.mq.annotations.AlMQProducer;
import com.akulaku.platform.components.mq.common.producer.AlMessageProducer;
import com.akulaku.platform.components.mq.common.producer.MQSMessage;
import com.akulaku.platform.components.mq.common.producer.MessageSendResult;
import com.akulaku.platform.components.mq.constants.MQType;
import com.bnc.livechat.api.constant.MqConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author: zouxy@akulaku.com
 * @date: 2021/7/26
 */
@Component
@Slf4j
public class UpdateAvatarEventSender {

    @AlMQProducer(producerGroup = MqConstant.UPDATE_AVATAR_EVENT_GROUP, mqType = MQType.ROCKETMQ)
    private AlMessageProducer producer;

    public void sendMessageAsync(String message) {
        producer.sendMessageAsync(new MQSMessage(MqConstant.UPDATE_AVATAR_EVENT_TOPIC, message),
                sendResult -> log(MqConstant.UPDATE_AVATAR_EVENT_TOPIC, sendResult));
    }

    private void log(String topic, MessageSendResult sendResult) {
        log.info("send message to topic {} completed, result:{}, err:{}",
                topic, sendResult.getMessageStatus(), sendResult.getE());
    }

    public void sendUpdateNotesMessageAsync(String message) {
        producer.sendMessageAsync(new MQSMessage("UPDATE_FRIENDS_EVENT_TOPIC", message),
                sendResult -> log(MqConstant.UPDATE_NOTES_EVENT_GROUP, sendResult));
    }
}