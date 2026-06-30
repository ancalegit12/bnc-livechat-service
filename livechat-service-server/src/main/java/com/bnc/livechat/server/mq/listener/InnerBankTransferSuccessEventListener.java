package com.bnc.livechat.server.mq.listener;


import com.akulaku.platform.components.mq.annotations.AlMQConsumer;
import com.akulaku.platform.components.mq.common.consumer.MQMessageResponse;
import com.akulaku.platform.components.mq.constants.MQMessageStatus;
import com.akulaku.platform.components.mq.constants.MQType;
import com.akulaku.platform.components.serviceframework.client.annotations.ALClient;
import com.alibaba.fastjson.JSONObject;
import com.bnc.livechat.api.constant.MqConstant;
import com.bnc.livechat.api.dto.message.LivechatInnerBankTransferSuccessMessage;
import com.bnc.livechat.api.service.TransferMessageService;
import com.byb.api.message.InnerBankTransferSuccessMessage;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;


/**
 * @description: 行内转账成功事件监听
 * @author: zouxy@akulaku.com
 * @date: 2021/7/27
 */
@Component
public class InnerBankTransferSuccessEventListener {

    @ALClient
    private TransferMessageService transferMessageService;

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InnerBankTransferSuccessEventListener.class);

    @AlMQConsumer(topic = MqConstant.INNER_BANK_TRANSFER_SUCCESS_EVENT_TOPIC, consumerGroup = MqConstant.INNER_BANK_TRANSFER_SUCCESS_LIVECHAT_GROUP, mqType = MQType.ROCKETMQ)
    public MQMessageStatus handleMessage(MQMessageResponse<InnerBankTransferSuccessMessage> request) {
        log.info("get InnerBankTransferSuccessLivechatMessage is {}", JSONObject.toJSONString(request));

        LivechatInnerBankTransferSuccessMessage livechatMessage = null;
        try {
            livechatMessage = castType(request.getMsgs());
        } catch (Exception e) {
            log.error("Casting InnerBankTransferSuccessLivechatMessage to LivechatInnerBankTransferSuccessMessage errors {}",
                    JSONObject.toJSONString(request), e);
            return MQMessageStatus.SUCCESS;
        }

        try {
            if (!Objects.isNull(livechatMessage)) {
                transferMessageService.handleInnerBankTransferSuccessEvent(livechatMessage);
            }
        } catch (Throwable t) {
            log.error("Handle InnerBankTransferSuccessLivechatMessage errors {}", JSONObject.toJSONString(request), t);
            return MQMessageStatus.FAILED;
        }

        return MQMessageStatus.SUCCESS;
    }

    private LivechatInnerBankTransferSuccessMessage castType(InnerBankTransferSuccessMessage message) {
        LivechatInnerBankTransferSuccessMessage livechatMessage = new LivechatInnerBankTransferSuccessMessage();
        BeanUtils.copyProperties(message, livechatMessage);
        return livechatMessage;
    }
}
