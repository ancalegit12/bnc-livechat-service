package com.bnc.livechat.server.mq.listener;

import com.akulaku.platform.components.mq.annotations.AlMQConsumer;
import com.akulaku.platform.components.mq.common.consumer.MQMessageResponse;
import com.akulaku.platform.components.mq.constants.MQMessageStatus;
import com.akulaku.platform.components.mq.constants.MQType;
import com.bnc.livechat.api.constant.MqConstant;
import com.bnc.livechat.api.dto.message.RedPacketShareMsgReq;
import com.bnc.livechat.server.manager.InstantMessageManager;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class GroupRedPacketShareMessageListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(GroupRedPacketShareMessageListener.class);

    @Resource
    private InstantMessageManager instantMessageManager;

    /**
     * 处理群红包分享提示消息
     *
     * @param request
     * @return
     */
    @AlMQConsumer(topic = MqConstant.GROUP_RED_PACKET_SHARE_TOPIC, consumerGroup = MqConstant.GROUP_RED_PACKET_SHARE_GROUP, mqType = MQType.ROCKETMQ)
    public MQMessageStatus handleMessage(MQMessageResponse<RedPacketShareMsgReq> request) {
        LOGGER.info("Receiving Group red packet share message:{}", request.getMsgs());
        instantMessageManager.sendGroupRedPaketShareMessage(request.getMsgs());
        return MQMessageStatus.SUCCESS;
    }
}
