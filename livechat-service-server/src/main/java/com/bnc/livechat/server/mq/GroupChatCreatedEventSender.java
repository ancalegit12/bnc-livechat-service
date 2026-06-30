package com.bnc.livechat.server.mq;

import com.akulaku.platform.components.mq.annotations.AlMQProducer;
import com.akulaku.platform.components.mq.common.producer.AlMessageProducer;
import com.akulaku.platform.components.mq.common.producer.MQSMessage;
import com.akulaku.platform.components.mq.common.producer.MessageSendResult;
import com.akulaku.platform.components.mq.constants.MQType;
import com.bnc.livechat.api.constant.MqConstant;
import com.bnc.livechat.api.dto.message.GroupChatCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author: zouxy@akulaku.com
 */
@Component
@Slf4j
public class GroupChatCreatedEventSender {

    @AlMQProducer(producerGroup = MqConstant.GROUP_CHAT_CREATED_GROUP, mqType = MQType.ROCKETMQ)
    private AlMessageProducer producer;

    @Value("${publish.event.group.chat.created:false}")
    private boolean publishGroupChatCreatedEvent;

    public void sendMessageAsync(GroupChatCreatedEvent message) {
        if (publishGroupChatCreatedEvent) {
            producer.sendMessageAsync(new MQSMessage(MqConstant.GROUP_CHAT_CREATED_TOPIC, message),
                    sendResult -> log(MqConstant.GROUP_CHAT_CREATED_TOPIC, sendResult));
        }
    }

    public void sendGroupCreateUserTag(Long uid) {
        // 创建群聊场景，key值使用tag13，value值固定为1
        String message = "{\"uid\":" + uid + ",\"tag13\": " + 1 + "}";
        producer.sendMessageAsync(new MQSMessage(MqConstant.USER_TAGS_LIST_TOPIC, message),
                sendResult -> log(MqConstant.USER_TAGS_LIST_TOPIC, sendResult));
    }

    private void log(String topic, MessageSendResult sendResult) {
        log.info("send message to topic {} completed, result:{}, err:{}",
                topic, sendResult.getMessageStatus(), sendResult.getE());
    }
}