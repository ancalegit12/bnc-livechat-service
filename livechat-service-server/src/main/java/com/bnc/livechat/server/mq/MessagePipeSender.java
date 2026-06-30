package com.bnc.livechat.server.mq;

import com.akulaku.platform.components.mq.annotations.AlMQProducer;
import com.akulaku.platform.components.mq.common.producer.AlMessageProducer;
import com.akulaku.platform.components.mq.common.producer.MQSMessage;
import com.akulaku.platform.components.mq.common.producer.MessageSendResult;
import com.akulaku.platform.components.mq.constants.MQType;
import com.bnc.livechat.api.constant.MqConstant;
import com.bnc.livechat.api.dto.message.MessageSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


@Component
public class MessagePipeSender {

    @AlMQProducer(producerGroup = MqConstant.MESSAGE_PIPE_GROUP, mqType = MQType.ROCKETMQ)
    private AlMessageProducer producer;

    private static final Logger LOGGER = LoggerFactory.getLogger(MessagePipeSender.class);

    public void sendMessage(MessageSource message) {
        message.applyMessageIdempotence();
        MessageSendResult sendResult = producer.sendMessage(new MQSMessage(MqConstant.MESSAGE_PIPE_TOPIC, message));
        log(MqConstant.MESSAGE_PIPE_TOPIC, sendResult);
    }

    public void sendMessageAsync(MessageSource message) {
        message.applyMessageIdempotence();
        producer.sendMessageAsync(new MQSMessage(MqConstant.MESSAGE_PIPE_TOPIC, message),
                sendResult -> log(MqConstant.MESSAGE_PIPE_TOPIC, sendResult));
    }

    private void log(String topic, MessageSendResult sendResult) {
        LOGGER.info("send message to topic {} completed, result:{}, err:{}",
                topic, sendResult.getMessageStatus(), sendResult.getE());
    }
}