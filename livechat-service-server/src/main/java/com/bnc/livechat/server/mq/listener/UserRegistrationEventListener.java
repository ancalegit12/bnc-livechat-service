package com.bnc.livechat.server.mq.listener;


import com.akulaku.platform.components.base.util.domain.ALResponse;
import com.akulaku.platform.components.mq.annotations.AlMQConsumer;
import com.akulaku.platform.components.mq.common.consumer.MQMessageResponse;
import com.akulaku.platform.components.mq.constants.MQMessageStatus;
import com.akulaku.platform.components.mq.constants.MQType;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.service.ImUserService;
import com.byb.api.constant.MqConstant;
import org.springframework.stereotype.Component;


/**
 * @description: 用户注册事件监听
 * @author: zouxy@akulaku.com
 * @date: 2021/7/27
 */
@Component
public class UserRegistrationEventListener {

    @ALClient
    private ImUserService imUserService;

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserRegistrationEventListener.class);

    @AlMQConsumer(topic = MqConstant.USER_REGISTRATION_EVENT_TOPIC, consumerGroup = MqConstant.USER_REGISTRATION_EVENT_GROUP, mqType = MQType.ROCKETMQ)
    public MQMessageStatus handleMessage(MQMessageResponse<String> request) {
        log.info("get UserRegistrationEvent message is {}", JSONObject.toJSONString(request));
        try {
            ALResponse<Void> response = imUserService.handleAppUserRegistrationEvent(request.getMsgs());
            return response.resultIsSuccess() ? MQMessageStatus.SUCCESS : MQMessageStatus.FAILED;
        } catch (Throwable t) {
            log.error("Handle UserRegistrationEvent Message errors {}", JSONObject.toJSONString(request), t);
            return MQMessageStatus.FAILED;
        }

    }
}
