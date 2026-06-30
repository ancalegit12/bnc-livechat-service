package com.bnc.livechat.server.mq.listener;

import com.akulaku.platform.components.mq.annotations.AlMQConsumer;
import com.akulaku.platform.components.mq.common.consumer.MQMessageResponse;
import com.akulaku.platform.components.mq.constants.MQMessageStatus;
import com.akulaku.platform.components.mq.constants.MQType;
import com.bnc.livechat.api.constant.ImErrorCode;
import com.bnc.livechat.api.constant.MqConstant;
import com.bnc.livechat.api.dto.message.MessageSource;
import com.bnc.livechat.server.dispatcher.DispatchResult;
import com.bnc.livechat.server.dispatcher.MessageDispatcher;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @description: 通知类型消息消费者
 * @author: zouxy@akulaku.com
 * @date: 2022/7/14
 */
@Component
public class MessagePipeListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(MessagePipeListener.class);

    @AlMQConsumer(topic = MqConstant.MESSAGE_PIPE_TOPIC, consumerGroup = MqConstant.MESSAGE_PIPE_GROUP, mqType = MQType.ROCKETMQ)
    public MQMessageStatus handleMessage(MQMessageResponse<MessageSource> request) {
        LOGGER.info("Receiving message source:{}", request.getMsgs());
        MessageSource messageSource = request.getMsgs();

        if (Objects.isNull(messageSource)) {
            return MQMessageStatus.SUCCESS;
        }

        if (isMessageInvalid(messageSource)) {
            LOGGER.warn("Abort invalid message {}", messageSource);
            return MQMessageStatus.SUCCESS;
        }

        return handleDispatchResult(MessageDispatcher.selectAndDispatch(messageSource));
    }

    private MQMessageStatus handleDispatchResult(DispatchResult result) {
        if (result.getSuccessFlag()) {
            return MQMessageStatus.SUCCESS;
        }

        if (isNotRetryableError(result.getErrorCode())) {
            return MQMessageStatus.SUCCESS;
        }

        return MQMessageStatus.FAILED;
    }

    private boolean isNotRetryableError(String errorCode) {
        if (groupNotFound(errorCode)) {
            return true;
        }

        return false;
    }

    private boolean groupNotFound(String errorCode) {
        return StringUtils.equals(ImErrorCode.GROUP_NOT_FOUND, errorCode);
    }

    private boolean isMessageInvalid(MessageSource messageSource) {
        if (Objects.isNull(messageSource.getFrom()) || StringUtils.isBlank(messageSource.getTo())) {
            return true;
        }

        if (StringUtils.equals(messageSource.getFrom().toString(), messageSource.getTo())) {
            LOGGER.warn("From and to can't be the same {} {}", messageSource.getFrom(), messageSource.getTo());
            return true;
        }

        return false;
    }
}
