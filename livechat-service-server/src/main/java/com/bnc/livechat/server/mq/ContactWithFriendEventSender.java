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
 * 重构后的联系人相关更新触发点
 * 好友的新增、封锁、修改信息的相关场景
 */
@Component
@Slf4j
public class ContactWithFriendEventSender {

    @AlMQProducer(producerGroup = MqConstant.ES_NEW_CONTACTS_WITH_FRIEND_TAG_GROUP, mqType = MQType.ROCKETMQ)
    private AlMessageProducer producer;

    public void sendMessageAsync(String message) {
        producer.sendMessageAsync(new MQSMessage(MqConstant.ES_NEW_CONTACTS_WITH_FRIEND_TAG_TOPIC, message),
                sendResult -> log(MqConstant.ES_NEW_CONTACTS_WITH_FRIEND_TAG_TOPIC, sendResult));
    }

    private void log(String topic, MessageSendResult sendResult) {
        log.info("send message to topic {} completed, result:{}, err:{}",
                topic, sendResult.getMessageStatus(), sendResult.getE());
    }
}